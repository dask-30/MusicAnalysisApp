package org.example.backend.utils.musicxml;

import org.example.backend.exceptions.InvalidFileException;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

@Component
public class MusicXmlProcessor {

    public ProcessedScore process(byte[] upload) throws InvalidFileException {
        if (upload == null || upload.length == 0) {
            throw new InvalidFileException("File is empty");
        }

        boolean isMxl = MxlArchive.isZip(upload);
        byte[] scoreXml = isMxl ? MxlArchive.extractScoreXml(upload) : upload;

        Document document = SecureXmlParser.parse(scoreXml);
        validateIsScore(document);

        byte[] mxl = isMxl ? upload : MxlArchive.create(scoreXml);
        return new ProcessedScore(mxl, extractTitle(document), extractComposer(document));
    }

    private void validateIsScore(Document document) throws InvalidFileException {
        String root = document.getDocumentElement().getTagName();
        if (!root.equals("score-partwise") && !root.equals("score-timewise")) {
            throw new InvalidFileException("File is not a MusicXML score");
        }
    }

    private String extractTitle(Document document) {
        String workTitle = firstText(document.getElementsByTagName("work-title"));
        return workTitle != null ? workTitle : firstText(document.getElementsByTagName("movement-title"));
    }

    private String extractComposer(Document document) {
        NodeList creators = document.getElementsByTagName("creator");
        for (int i = 0; i < creators.getLength(); i++) {
            Element creator = (Element) creators.item(i);
            if ("composer".equals(creator.getAttribute("type"))) {
                return textOrNull(creator);
            }
        }
        return null;
    }

    private String firstText(NodeList nodes) {
        return nodes.getLength() == 0 ? null : textOrNull(nodes.item(0));
    }

    private String textOrNull(Node node) {
        String text = node.getTextContent().trim();
        return text.isEmpty() ? null : text;
    }
}
