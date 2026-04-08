package com.example.rag.service;

import com.example.rag.dto.document.DocumentDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文档上传、索引与删除服务。
 */
public interface DocumentService {

    DocumentDTO upload(Long knowledgeBaseId, MultipartFile file);

    List<DocumentDTO> list(Long knowledgeBaseId, String parseStatus, String indexStatus);

    DocumentDTO get(Long documentId);

    void delete(Long documentId);

    void deleteFromKnowledgeBase(Long knowledgeBaseId, Long documentId);
}
