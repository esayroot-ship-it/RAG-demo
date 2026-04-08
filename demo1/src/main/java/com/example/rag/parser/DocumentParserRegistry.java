package com.example.rag.parser;

import com.example.rag.common.BusinessException;
import com.example.rag.common.ErrorCode;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 解析器注册中心，根据文件类型路由到对应解析器。
 */
@Component
public class DocumentParserRegistry {

    private final Map<String, DocumentParser> parserMap;

    public DocumentParserRegistry(List<DocumentParser> parsers) {
        this.parserMap = parsers.stream()
                .collect(Collectors.toMap(parser -> parser.supportType().toLowerCase(Locale.ROOT), Function.identity()));
    }

    public DocumentParser getParser(String fileType) {
        DocumentParser parser = parserMap.get(fileType.toLowerCase(Locale.ROOT));
        if (parser == null) {
            throw new BusinessException(ErrorCode.FILE_TYPE_UNSUPPORTED, "不支持的文件类型: " + fileType);
        }
        return parser;
    }
}
