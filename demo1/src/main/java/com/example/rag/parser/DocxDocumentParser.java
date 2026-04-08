package com.example.rag.parser;

import com.example.rag.common.BusinessException;
import com.example.rag.common.ErrorCode;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

/**
 * DOCX 文档解析器。
 */
@Component
public class DocxDocumentParser implements DocumentParser {

    @Override
    public String supportType() {
        return "docx";
    }

    @Override
    public String parse(Path filePath) {
        try (InputStream inputStream = Files.newInputStream(filePath);
             XWPFDocument document = new XWPFDocument(inputStream)) {
            return document.getParagraphs()
                    .stream()
                    .map(XWPFParagraph::getText)
                    .collect(Collectors.joining("\n\n"));
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.DOCUMENT_PARSE_ERROR, "DOCX 解析失败: " + exception.getMessage());
        }
    }
}
