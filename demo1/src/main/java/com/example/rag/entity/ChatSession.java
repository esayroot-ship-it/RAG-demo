package com.example.rag.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 多轮会话实体。
 */
@Data
@TableName("chat_session")
@EqualsAndHashCode(callSuper = true)
public class ChatSession extends BaseEntity {

    private String title;

    private Long knowledgeBaseId;
}
