package com.example.rag.controller;

import com.example.rag.common.ApiResponse;
import com.example.rag.dto.document.DocumentDTO;
import com.example.rag.dto.kb.KnowledgeBaseCreateRequest;
import com.example.rag.dto.kb.KnowledgeBaseDTO;
import com.example.rag.service.DocumentService;
import com.example.rag.service.KnowledgeBaseService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 知识库管理接口。
 */
@Validated
@RestController
@RequestMapping("/api/knowledge-bases")
public class KnowledgeBaseController {

    private final KnowledgeBaseService knowledgeBaseService;
    private final DocumentService documentService;

    public KnowledgeBaseController(KnowledgeBaseService knowledgeBaseService, DocumentService documentService) {
        this.knowledgeBaseService = knowledgeBaseService;
        this.documentService = documentService;
    }

    /**
     * 新建知识库。
     */
    @PostMapping
    public ApiResponse<KnowledgeBaseDTO> create(@Valid @RequestBody KnowledgeBaseCreateRequest request) {
        return ApiResponse.success(knowledgeBaseService.create(request));
    }

    /**
     * 查询知识库列表。
     */
    @GetMapping
    public ApiResponse<List<KnowledgeBaseDTO>> list() {
        return ApiResponse.success(knowledgeBaseService.list());
    }

    /**
     * 查询知识库下的文档列表。
     */
    @GetMapping("/{knowledgeBaseId}/documents")
    public ApiResponse<List<DocumentDTO>> listDocuments(@PathVariable Long knowledgeBaseId) {
        return ApiResponse.success(documentService.list(knowledgeBaseId, null, null));
    }

    /**
     * 上传文档并同步完成索引。
     */
    @PostMapping(value = "/{knowledgeBaseId}/documents/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<DocumentDTO> upload(@PathVariable Long knowledgeBaseId, @RequestPart("file") MultipartFile file) {
        return ApiResponse.success(documentService.upload(knowledgeBaseId, file));
    }

    /**
     * 删除知识库下的文档及其向量数据。
     */
    @DeleteMapping("/{knowledgeBaseId}/documents/{documentId}")
    public ApiResponse<Void> deleteDocument(@PathVariable Long knowledgeBaseId, @PathVariable Long documentId) {
        documentService.deleteFromKnowledgeBase(knowledgeBaseId, documentId);
        return ApiResponse.success(null);
    }
}
