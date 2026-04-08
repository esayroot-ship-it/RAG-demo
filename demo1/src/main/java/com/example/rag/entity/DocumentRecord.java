package com.example.rag.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文档元数据与索引状态记录。
 */
@Data
@TableName("document_record")
@EqualsAndHashCode(callSuper = true)
public class DocumentRecord extends BaseEntity {

    private Long knowledgeBaseId;

    private String fileName;

    private String originalFileName;

    private String fileType;

    private String storagePath;

    private Long fileSize;

    private String fileHash;

    private String parseStatus;

    private String indexStatus;

    private Integer chunkCount;

    private String errorMessage;
}
