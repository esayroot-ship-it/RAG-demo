package com.example.rag.dto.chat;

import lombok.Data;

import java.util.List;

/**
 * SSE 流式事件 DTO。
 */
@Data
public class ChatStreamEventDTO {

    private String event;

    private String content;

    private Long sessionId;

    private Long userMessageId;

    private Long assistantMessageId;

    private Boolean done;

    private String errorMessage;

    private List<SourceChunkDTO> sources;
}
