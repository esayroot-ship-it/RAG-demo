package com.example.rag.dto.kb;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识库数据传输对象。
 */
@Data
public class KnowledgeBaseDTO {

    private Long id;

    private String name;

    private String description;

    private Long documentCount;

    private LocalDateTime createdAt;
}
