package com.example.rag.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文档切片记录。
 */
@Data
@TableName("document_chunk")
@EqualsAndHashCode(callSuper = true)
public class DocumentChunk extends BaseEntity {

    private Long knowledgeBaseId;

    private Long documentId;

    private String fileName;

    private Integer paragraphNo;

    private Integer chunkNo;

    @TableField("chunk_text")
    private String chunkText;

    private String vectorId;

    private String indexStatus;
}
