package com.example.rag.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.rag.common.BusinessException;
import com.example.rag.common.ErrorCode;
import com.example.rag.dto.kb.KnowledgeBaseCreateRequest;
import com.example.rag.dto.kb.KnowledgeBaseDTO;
import com.example.rag.entity.DocumentRecord;
import com.example.rag.entity.KnowledgeBase;
import com.example.rag.mapper.DocumentRecordMapper;
import com.example.rag.mapper.KnowledgeBaseMapper;
import com.example.rag.service.KnowledgeBaseService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 知识库服务实现。
 */
@Service
public class KnowledgeBaseServiceImpl implements KnowledgeBaseService {

    private final KnowledgeBaseMapper knowledgeBaseMapper;
    private final DocumentRecordMapper documentRecordMapper;

    public KnowledgeBaseServiceImpl(KnowledgeBaseMapper knowledgeBaseMapper, DocumentRecordMapper documentRecordMapper) {
        this.knowledgeBaseMapper = knowledgeBaseMapper;
        this.documentRecordMapper = documentRecordMapper;
    }

    @Override
    public KnowledgeBaseDTO create(KnowledgeBaseCreateRequest request) {
        KnowledgeBase knowledgeBase = new KnowledgeBase();
        knowledgeBase.setName(request.getName());
        knowledgeBase.setDescription(request.getDescription());
        knowledgeBaseMapper.insert(knowledgeBase);
        return toDto(knowledgeBase, 0L);
    }

    @Override
    public List<KnowledgeBaseDTO> list() {
        return knowledgeBaseMapper.selectList(new LambdaQueryWrapper<KnowledgeBase>()
                        .orderByDesc(KnowledgeBase::getCreatedAt))
                .stream()
                .map(item -> {
                    Long count = documentRecordMapper.selectCount(new LambdaQueryWrapper<DocumentRecord>()
                            .eq(DocumentRecord::getKnowledgeBaseId, item.getId()));
                    return toDto(item, count);
                })
                .toList();
    }

    @Override
    public KnowledgeBase getByIdOrThrow(Long knowledgeBaseId) {
        KnowledgeBase knowledgeBase = knowledgeBaseMapper.selectById(knowledgeBaseId);
        if (knowledgeBase == null) {
            throw new BusinessException(ErrorCode.KNOWLEDGE_BASE_NOT_FOUND);
        }
        return knowledgeBase;
    }

    private KnowledgeBaseDTO toDto(KnowledgeBase knowledgeBase, Long documentCount) {
        KnowledgeBaseDTO dto = new KnowledgeBaseDTO();
        BeanUtils.copyProperties(knowledgeBase, dto);
        dto.setDocumentCount(documentCount);
        return dto;
    }
}
