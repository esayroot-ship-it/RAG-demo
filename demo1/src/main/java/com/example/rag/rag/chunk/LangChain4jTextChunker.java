package com.example.rag.rag.chunk;

import com.example.rag.config.RagProperties;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 使用 LangChain4j 的切片工具按段落优先切分。
 */
@Component
public class LangChain4jTextChunker implements TextChunker {

    private final DocumentSplitter splitter;
    private final int chunkSize;

    public LangChain4jTextChunker(RagProperties ragProperties) {
        this.chunkSize = ragProperties.getChunk().getSize();
        this.splitter = DocumentSplitters.recursive(
                this.chunkSize,
                ragProperties.getChunk().getOverlap()
        );
    }

    @Override
    public List<ChunkFragment> chunk(String cleanedText) {
        if (cleanedText == null || cleanedText.isBlank()) {
            return List.of();
        }

        List<String> paragraphs = extractParagraphs(cleanedText);
        List<ChunkFragment> results = new ArrayList<>();
        int chunkNo = 1;

        for (int index = 0; index < paragraphs.size(); index++) {
            String paragraph = paragraphs.get(index);
            if (paragraph.length() <= chunkSize) {
                results.add(ChunkFragment.builder()
                        .paragraphNo(index + 1)
                        .chunkNo(chunkNo++)
                        .content(paragraph)
                        .build());
                continue;
            }

            List<TextSegment> segments = splitter.split(Document.from(paragraph));
            for (TextSegment segment : segments) {
                results.add(ChunkFragment.builder()
                        .paragraphNo(index + 1)
                        .chunkNo(chunkNo++)
                        .content(segment.text())
                        .build());
            }
        }
        return results;
    }

    private List<String> extractParagraphs(String cleanedText) {
        String[] rawParagraphs = cleanedText.split("\\n\\s*\\n");
        List<String> paragraphs = new ArrayList<>();
        for (String rawParagraph : rawParagraphs) {
            String paragraph = rawParagraph.trim();
            if (!paragraph.isBlank()) {
                paragraphs.add(paragraph);
            }
        }
        return paragraphs;
    }
}
