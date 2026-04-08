package com.example.rag.dto.chat;

import lombok.Data;

import java.util.List;

/**
 * 对话响应 DTO。
 */
@Data
public class ChatAnswerDTO {

    private Long sessionId;

    private Long assistantMessageId;

    private Boolean ragEnabled;

    private String answer;

    private List<SourceChunkDTO> sources;
}
