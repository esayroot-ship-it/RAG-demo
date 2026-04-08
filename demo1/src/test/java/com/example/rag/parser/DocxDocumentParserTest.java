package com.example.rag.parser;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class DocxDocumentParserTest {

    @TempDir
    Path tempDir;

    @Test
    void preservesParagraphBoundariesWithBlankLines() throws Exception {
        Path filePath = tempDir.resolve("sample.docx");

        try (XWPFDocument document = new XWPFDocument();
             OutputStream outputStream = Files.newOutputStream(filePath)) {
            document.createParagraph().createRun().setText("第一段");
            document.createParagraph().createRun().setText("第二段");
            document.write(outputStream);
        }

        DocxDocumentParser parser = new DocxDocumentParser();

        assertThat(parser.parse(filePath)).isEqualTo("第一段\n\n第二段");
    }
}
