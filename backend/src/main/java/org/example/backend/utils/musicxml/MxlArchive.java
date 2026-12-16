package org.example.backend.utils.musicxml;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import org.example.backend.exceptions.InvalidFileException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public final class MxlArchive {

    private static final int MAX_UNCOMPRESSED_SIZE = 20 * 1024 * 1024;
    private static final String MIMETYPE_ENTRY = "mimetype";
    private static final String MIMETYPE = "application/vnd.recordare.musicxml";
    private static final String CONTAINER_ENTRY = "META-INF/container.xml";
    private static final String SCORE_ENTRY = "score.musicxml";
    private static final String CONTAINER_XML = """
            <?xml version="1.0" encoding="UTF-8"?>
            <container>
              <rootfiles>
                <rootfile full-path="%s" media-type="application/vnd.recordare.musicxml+xml"/>
              </rootfiles>
            </container>
            """.formatted(SCORE_ENTRY);

    private MxlArchive() {}

    public static boolean isZip(byte[] data) {
        return data.length >= 4 && data[0] == 'P' && data[1] == 'K' && data[2] == 3 && data[3] == 4;
    }

    public static byte[] extractScoreXml(byte[] mxl) throws InvalidFileException {
        Map<String, byte[]> entries = readEntries(mxl);
        String rootPath = findRootFilePath(entries);
        byte[] scoreXml = entries.get(rootPath);
        if (scoreXml == null) {
            throw new InvalidFileException("Score file '" + rootPath + "' is missing from the MXL");
        }
        return scoreXml;
    }

    public static byte[] create(byte[] scoreXml) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
                ZipOutputStream zip = new ZipOutputStream(out)) {
            writeStoredEntry(zip, MIMETYPE_ENTRY, MIMETYPE.getBytes(StandardCharsets.US_ASCII));
            writeEntry(zip, CONTAINER_ENTRY, CONTAINER_XML.getBytes(StandardCharsets.UTF_8));
            writeEntry(zip, SCORE_ENTRY, scoreXml);
            zip.finish();
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create MXL archive", e);
        }
    }

    private static Map<String, byte[]> readEntries(byte[] zipData) throws InvalidFileException {
        Map<String, byte[]> entries = new HashMap<>();
        long totalSize = 0;
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(zipData))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }
                byte[] content = readLimited(zip, MAX_UNCOMPRESSED_SIZE - totalSize);
                totalSize += content.length;
                entries.put(entry.getName(), content);
            }
        } catch (IOException e) {
            throw new InvalidFileException("File is not a valid MXL archive");
        }
        return entries;
    }

    private static byte[] readLimited(InputStream in, long limit) throws IOException, InvalidFileException {
        byte[] data = in.readNBytes((int) limit + 1);
        if (data.length > limit) {
            throw new InvalidFileException("MXL content is too large");
        }
        return data;
    }

    private static String findRootFilePath(Map<String, byte[]> entries) throws InvalidFileException {
        byte[] container = entries.get(CONTAINER_ENTRY);
        if (container == null) {
            throw new InvalidFileException("MXL is missing " + CONTAINER_ENTRY);
        }
        Document document = SecureXmlParser.parse(container);
        NodeList rootFiles = document.getElementsByTagName("rootfile");
        if (rootFiles.getLength() == 0) {
            throw new InvalidFileException("MXL container does not reference a score");
        }
        return ((Element) rootFiles.item(0)).getAttribute("full-path");
    }

    private static void writeStoredEntry(ZipOutputStream zip, String name, byte[] content) throws IOException {
        CRC32 crc = new CRC32();
        crc.update(content);
        ZipEntry entry = new ZipEntry(name);
        entry.setMethod(ZipEntry.STORED);
        entry.setSize(content.length);
        entry.setCompressedSize(content.length);
        entry.setCrc(crc.getValue());
        zip.putNextEntry(entry);
        zip.write(content);
        zip.closeEntry();
    }

    private static void writeEntry(ZipOutputStream zip, String name, byte[] content) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content);
        zip.closeEntry();
    }
}
