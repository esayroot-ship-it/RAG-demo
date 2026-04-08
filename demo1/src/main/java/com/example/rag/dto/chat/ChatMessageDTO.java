package com.example.rag.dto.chat;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息详情 DTO。
 */
@Data
public class ChatMessageDTO {

    private Long id;

    private Long sessionId;

    private String role;

    private String content;

    private Boolean ragEnabled;

    private String modelName;

    private List<SourceChunkDTO> sourceChunks;

    private LocalDateTime createdAt;
}
