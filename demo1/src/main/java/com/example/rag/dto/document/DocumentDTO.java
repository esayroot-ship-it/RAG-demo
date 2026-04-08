package com.example.rag.dto.document;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文档数据传输对象。
 */
@Data
public class DocumentDTO {

    private Long id;

    private Long knowledgeBaseId;

    private String fileName;

    private String originalFileName;

    private String fileType;

    private Long fileSize;

    private String parseStatus;

    private String indexStatus;

    private Integer chunkCount;

    private String errorMessage;

    private LocalDateTime createdAt;
}
