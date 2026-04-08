package com.example.rag.dto.chat;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 发送消息请求。
 */
@Data
public class ChatRequest {

    @NotBlank(message = "问题不能为空")
    private String question;

    /**
     * 是否启用 RAG 检索增强。
     */
    private Boolean useRag = Boolean.TRUE;

    /**
     * 当前提问可显式指定知识库；为空时回退到会话绑定的知识库。
     */
    private Long knowledgeBaseId;

    /**
     * 检索返回的上下文片段数量。
     */
    private Integer topK;
}
