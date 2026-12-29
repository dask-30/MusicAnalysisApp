**how to run:**
```bash
cd omr-service
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
$env:HOMR_DIR = "D:\git\clones\homr"
uvicorn main:app --host 127.0.0.1 --port 8000
```