import os
import shutil
import subprocess
import tempfile
import threading
from pathlib import Path

from fastapi import FastAPI, File, HTTPException, Response, UploadFile
from PIL import Image, ImageOps, UnidentifiedImageError

HOMR_DIR = Path(os.environ["HOMR_DIR"])  # folder with HOMR's pyproject.toml
TIMEOUT_SECONDS = int(os.getenv("OMR_TIMEOUT", "900"))
MAX_PAGES = 10
MAX_BYTES = 15 * 1024 * 1024

app = FastAPI(title="OMR service")
homr_lock = threading.Lock()  # one recognition at a time


@app.get("/health")
def health():
    return {"status": "ok"}


def save_page(upload: UploadFile, target: Path) -> None:
    if upload.size and upload.size > MAX_BYTES:
        raise HTTPException(413, f"{upload.filename} is larger than 15 MB")
    try:
        with Image.open(upload.file) as image:
            # phone photos are often rotated only in their metadata
            ImageOps.exif_transpose(image).convert("RGB").save(target)
    except (UnidentifiedImageError, OSError):
        raise HTTPException(422, f"{upload.filename} is not a readable image")


def run_homr(pages: list[Path]) -> None:
    # otherwise Poetry would use this service's virtualenv instead of HOMR's
    env = {k: v for k, v in os.environ.items() if k != "VIRTUAL_ENV"}
    env["PYTHONIOENCODING"] = "utf-8"
    command = [shutil.which("poetry") or "poetry", "run", "homr", *map(str, pages)]
    try:
        result = subprocess.run(
            command, cwd=HOMR_DIR, env=env, capture_output=True,
            encoding="utf-8", errors="replace", timeout=TIMEOUT_SECONDS,
        )
    except subprocess.TimeoutExpired:
        raise HTTPException(504, "Recognition took too long")

    if result.returncode != 0:
        print(result.stderr)
        raise HTTPException(422, "HOMR could not read these images")


@app.post("/recognize")
def recognize(files: list[UploadFile] = File(...)):
    if len(files) > MAX_PAGES:
        raise HTTPException(413, f"Send at most {MAX_PAGES} pages")

    with tempfile.TemporaryDirectory() as folder:
        work = Path(folder)
        pages = []
        for number, upload in enumerate(files, start=1):
            page = work / f"page_{number:02}.png"
            save_page(upload, page)
            pages.append(page)

        with homr_lock:
            run_homr(pages)

        # HOMR writes the result, merged or not, under the first page's name
        output = pages[0].with_suffix(".musicxml")
        if not output.exists():
            raise HTTPException(500, "HOMR produced no MusicXML")

        return Response(output.read_bytes(),
                        media_type="application/vnd.recordare.musicxml+xml")