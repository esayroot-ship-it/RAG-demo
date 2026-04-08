package com.example.rag.parser;

import com.example.rag.common.BusinessException;
import com.example.rag.common.ErrorCode;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Markdown 文档解析器。
 */
@Component
public class MdDocumentParser implements DocumentParser {

    @Override
    public String supportType() {
        return "md";
    }

    @Override
    public String parse(Path filePath) {
        try {
            return Files.readString(filePath, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.DOCUMENT_PARSE_ERROR, "Markdown 解析失败: " + exception.getMessage());
        }
    }
}
