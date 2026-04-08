package com.example.rag.rag.chunk;

import com.example.rag.config.RagProperties;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class LangChain4jTextChunkerTest {

    @Test
    void keepsShortParagraphsAsSingleChunks() {
        RagProperties ragProperties = new RagProperties();
        ragProperties.getChunk().setSize(50);
        ragProperties.getChunk().setOverlap(10);

        LangChain4jTextChunker chunker = new LangChain4jTextChunker(ragProperties);
        List<ChunkFragment> fragments = chunker.chunk("第一段内容。\n\n第二段内容。");

        assertThat(fragments).hasSize(2);
        assertThat(fragments).extracting(ChunkFragment::getParagraphNo).containsExactly(1, 2);
        assertThat(fragments).extracting(ChunkFragment::getChunkNo).containsExactly(1, 2);
        assertThat(fragments).extracting(ChunkFragment::getContent).containsExactly("第一段内容。", "第二段内容。");
    }

    @Test
    void splitsOnlyOverlongParagraphs() {
        RagProperties ragProperties = new RagProperties();
        ragProperties.getChunk().setSize(40);
        ragProperties.getChunk().setOverlap(10);

        LangChain4jTextChunker chunker = new LangChain4jTextChunker(ragProperties);
        String longParagraph = String.join(" ", Collections.nCopies(20, "paragraph"));

        List<ChunkFragment> fragments = chunker.chunk(longParagraph);

        assertThat(fragments).hasSizeGreaterThan(1);
        assertThat(fragments).extracting(ChunkFragment::getParagraphNo).containsOnly(1);
        assertThat(fragments).extracting(ChunkFragment::getChunkNo)
                .containsExactly(IntStream.rangeClosed(1, fragments.size()).boxed().toArray(Integer[]::new));
        assertThat(fragments).allSatisfy(fragment -> assertThat(fragment.getContent()).isNotBlank());
    }
}
