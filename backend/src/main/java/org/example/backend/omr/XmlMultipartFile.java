package org.example.backend.omr;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import org.springframework.web.multipart.MultipartFile;

public record XmlMultipartFile(String filename, byte[] content) implements MultipartFile {
    public String getName() {
        return "file";
    }

    public String getOriginalFilename() {
        return filename;
    }

    public String getContentType() {
        return "application/vnd.recordare.musicxml+xml";
    }

    public boolean isEmpty() {
        return content.length == 0;
    }

    public long getSize() {
        return content.length;
    }

    public byte[] getBytes() {
        return content;
    }

    public InputStream getInputStream() {
        return new ByteArrayInputStream(content);
    }

    public void transferTo(File target) throws IOException {
        Files.write(target.toPath(), content);
    }
}
