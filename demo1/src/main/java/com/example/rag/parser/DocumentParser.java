package com.example.rag.parser;

import java.nio.file.Path;

/**
 * 文档解析器接口，不同文件类型分别实现。
 */
public interface DocumentParser {

    /**
     * 当前解析器支持的文件扩展名，不包含点号。
     */
    String supportType();

    /**
     * 将文档解析为纯文本。
     */
    String parse(Path filePath);
}
