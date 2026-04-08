package com.example.rag.rag.retriever;

import lombok.Builder;
import lombok.Data;

/**
 * 检索返回的上下文片段。
 */
@Data
@Builder
public class RetrievedChunk {

    private Long documentId;

    private String fileName;

    private Integer paragraphNo;

    private Integer chunkNo;

    private String chunkText;

    private Double score;
}
