package com.example.rag.dto.kb;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新建知识库请求。
 */
@Data
public class KnowledgeBaseCreateRequest {

    @NotBlank(message = "知识库名称不能为空")
    @Size(max = 128, message = "知识库名称长度不能超过 128")
    private String name;

    @Size(max = 512, message = "知识库描述长度不能超过 512")
    private String description;
}
