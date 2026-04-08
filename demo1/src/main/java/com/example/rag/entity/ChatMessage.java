package com.example.rag.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 会话消息实体。
 */
@Data
@TableName("chat_message")
@EqualsAndHashCode(callSuper = true)
public class ChatMessage extends BaseEntity {

    private Long sessionId;

    private String role;

    private String content;

    private Boolean ragEnabled;

    private String modelName;

    private String sourceChunksJson;
}
