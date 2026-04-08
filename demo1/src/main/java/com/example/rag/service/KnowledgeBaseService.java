package com.example.rag.service;

import com.example.rag.dto.kb.KnowledgeBaseCreateRequest;
import com.example.rag.dto.kb.KnowledgeBaseDTO;
import com.example.rag.entity.KnowledgeBase;

import java.util.List;

/**
 * 知识库服务。
 */
public interface KnowledgeBaseService {

    KnowledgeBaseDTO create(KnowledgeBaseCreateRequest request);

    List<KnowledgeBaseDTO> list();

    KnowledgeBase getByIdOrThrow(Long knowledgeBaseId);
}
