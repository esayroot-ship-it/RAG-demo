package com.example.rag.dto.chat;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会话列表 DTO。
 */
@Data
public class ChatSessionDTO {

    private Long id;

    private String title;

    private Long knowledgeBaseId;

    private Long messageCount;

    private String lastMessagePreview;

    private LocalDateTime lastMessageTime;

    private LocalDateTime createdAt;
}
