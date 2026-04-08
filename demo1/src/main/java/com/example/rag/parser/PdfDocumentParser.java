package com.example.rag.parser;

import com.example.rag.common.BusinessException;
import com.example.rag.common.ErrorCode;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;

/**
 * PDF 文档解析器。
 */
@Component
public class PdfDocumentParser implements DocumentParser {

    @Override
    public String supportType() {
        return "pdf";
    }

    @Override
    public String parse(Path filePath) {
        try (PDDocument document = Loader.loadPDF(filePath.toFile())) {
            return new PDFTextStripper().getText(document);
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.DOCUMENT_PARSE_ERROR, "PDF 解析失败: " + exception.getMessage());
        }
    }
}
