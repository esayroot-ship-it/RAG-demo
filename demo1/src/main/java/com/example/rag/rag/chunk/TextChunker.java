package com.example.rag.rag.chunk;

import java.util.List;

/**
 * 文本切片接口。
 */
public interface TextChunker {

    List<ChunkFragment> chunk(String cleanedText);
}
