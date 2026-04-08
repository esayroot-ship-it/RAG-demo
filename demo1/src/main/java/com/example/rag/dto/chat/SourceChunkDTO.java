package com.example.rag.dto.chat;

import lombok.Data;

/**
 * 命中的知识片段信息。
 */
@Data
public class SourceChunkDTO {

    private Long documentId;

    private String fileName;

    private Integer paragraphNo;

    private Integer chunkNo;

    private String chunkText;

    private Double score;
}
