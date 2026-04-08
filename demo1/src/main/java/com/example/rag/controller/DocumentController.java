package com.example.rag.controller;

import com.example.rag.common.ApiResponse;
import com.example.rag.dto.document.DocumentDTO;
import com.example.rag.service.DocumentService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 文档记录管理接口。
 */
@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    /**
     * 查询文档上传记录。
     */
    @GetMapping
    public ApiResponse<List<DocumentDTO>> list(
            @RequestParam(required = false) Long knowledgeBaseId,
            @RequestParam(required = false) String parseStatus,
            @RequestParam(required = false) String indexStatus
    ) {
        return ApiResponse.success(documentService.list(knowledgeBaseId, parseStatus, indexStatus));
    }

    /**
     * 查询文档详情。
     */
    @GetMapping("/{documentId}")
    public ApiResponse<DocumentDTO> get(@PathVariable Long documentId) {
        return ApiResponse.success(documentService.get(documentId));
    }

    /**
     * 删除文档记录、本地文件和向量数据。
     */
    @DeleteMapping("/{documentId}")
    public ApiResponse<Void> delete(@PathVariable Long documentId) {
        documentService.delete(documentId);
        return ApiResponse.success(null);
    }
}
