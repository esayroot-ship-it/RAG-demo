package com.example.rag.dto.chat;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建会话请求。
 */
@Data
public class CreateSessionRequest {

    @Size(max = 255, message = "会话标题长度不能超过 255")
    private String title;

    private Long knowledgeBaseId;
}
