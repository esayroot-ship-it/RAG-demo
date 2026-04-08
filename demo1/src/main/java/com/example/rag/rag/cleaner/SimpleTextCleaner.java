package com.example.rag.rag.cleaner;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 最小可运行版本的文本清洗实现。
 */
@Component
public class SimpleTextCleaner implements TextCleaner {

    @Override
    public String clean(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return "";
        }
        String normalized = rawText
                .replace("\uFEFF", "")
                .replace("\u0000", "")
                .replace("\r\n", "\n")
                .replace('\r', '\n');

        String[] lines = normalized.split("\n");
        List<String> cleanedLines = new ArrayList<>();
        boolean lastBlank = false;
        for (String line : lines) {
            String cleanedLine = line
                    .replaceAll("[\\t\\x0B\\f]+", " ")
                    .replaceAll("\\s{2,}", " ")
                    .trim();
            if (cleanedLine.isBlank()) {
                if (!lastBlank) {
                    cleanedLines.add("");
                }
                lastBlank = true;
                continue;
            }
            cleanedLines.add(cleanedLine);
            lastBlank = false;
        }
        return String.join("\n", cleanedLines).trim();
    }
}
