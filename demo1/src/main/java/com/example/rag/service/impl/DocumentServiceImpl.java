package com.example.rag.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.rag.client.QdrantClient;
import com.example.rag.common.BusinessException;
import com.example.rag.common.ErrorCode;
import com.example.rag.dto.document.DocumentDTO;
import com.example.rag.entity.DocumentChunk;
import com.example.rag.entity.DocumentRecord;
import com.example.rag.enums.DocumentIndexStatus;
import com.example.rag.enums.DocumentParseStatus;
import com.example.rag.mapper.DocumentChunkMapper;
import com.example.rag.mapper.DocumentRecordMapper;
import com.example.rag.parser.DocumentParserRegistry;
import com.example.rag.rag.chunk.ChunkFragment;
import com.example.rag.rag.chunk.TextChunker;
import com.example.rag.rag.cleaner.TextCleaner;
import com.example.rag.rag.embedding.EmbeddingService;
import com.example.rag.service.DocumentService;
import com.example.rag.service.FileStorageService;
import com.example.rag.service.KnowledgeBaseService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文档服务实现，负责上传、解析、切片、向量化和入库。
 */
@Service
public class DocumentServiceImpl implements DocumentService {

    private final KnowledgeBaseService knowledgeBaseService;
    private final FileStorageService fileStorageService;
    private final DocumentRecordMapper documentRecordMapper;
    private final DocumentChunkMapper documentChunkMapper;
    private final DocumentParserRegistry documentParserRegistry;
    private final TextCleaner textCleaner;
    private final TextChunker textChunker;
    private final EmbeddingService embeddingService;
    private final QdrantClient qdrantClient;

    public DocumentServiceImpl(
            KnowledgeBaseService knowledgeBaseService,
            FileStorageService fileStorageService,
            DocumentRecordMapper documentRecordMapper,
            DocumentChunkMapper documentChunkMapper,
            DocumentParserRegistry documentParserRegistry,
            TextCleaner textCleaner,
            TextChunker textChunker,
            EmbeddingService embeddingService,
            QdrantClient qdrantClient
    ) {
        this.knowledgeBaseService = knowledgeBaseService;
        this.fileStorageService = fileStorageService;
        this.documentRecordMapper = documentRecordMapper;
        this.documentChunkMapper = documentChunkMapper;
        this.documentParserRegistry = documentParserRegistry;
        this.textCleaner = textCleaner;
        this.textChunker = textChunker;
        this.embeddingService = embeddingService;
        this.qdrantClient = qdrantClient;
    }

    @Override
    public DocumentDTO upload(Long knowledgeBaseId, MultipartFile file) {
        knowledgeBaseService.getByIdOrThrow(knowledgeBaseId);
        FileStorageService.StoredFile storedFile = fileStorageService.save(knowledgeBaseId, file);

        DocumentRecord record = new DocumentRecord();
        record.setKnowledgeBaseId(knowledgeBaseId);
        record.setFileName(storedFile.storedFileName());
        record.setOriginalFileName(storedFile.originalFileName());
        record.setFileType(storedFile.fileType());
        record.setStoragePath(storedFile.storagePath().toString());
        record.setFileSize(storedFile.fileSize());
        record.setFileHash(storedFile.fileHash());
        record.setParseStatus(DocumentParseStatus.UPLOADED.name());
        record.setIndexStatus(DocumentIndexStatus.PENDING.name());
        record.setChunkCount(0);
        documentRecordMapper.insert(record);

        boolean parseDone = false;
        List<Long> createdChunkIds = new ArrayList<>();
        try {
            String parsedText = documentParserRegistry.getParser(storedFile.fileType()).parse(storedFile.storagePath());
            String cleanedText = textCleaner.clean(parsedText);
            if (cleanedText.isBlank()) {
                throw new BusinessException(ErrorCode.DOCUMENT_PARSE_ERROR, "解析后的文本为空");
            }
            parseDone = true;
            List<ChunkFragment> fragments = textChunker.chunk(cleanedText);
            if (fragments.isEmpty()) {
                throw new BusinessException(ErrorCode.DOCUMENT_PARSE_ERROR, "文档切片结果为空");
            }

            List<List<Double>> embeddings = embeddingService.embedTexts(
                    fragments.stream().map(ChunkFragment::getContent).toList()
            );
            if (embeddings.size() != fragments.size()) {
                throw new BusinessException(ErrorCode.EMBEDDING_ERROR, "向量数量与切片数量不一致");
            }

            List<QdrantClient.QdrantPoint> points = new ArrayList<>();
            for (int index = 0; index < fragments.size(); index++) {
                ChunkFragment fragment = fragments.get(index);
                DocumentChunk chunk = new DocumentChunk();
                chunk.setKnowledgeBaseId(knowledgeBaseId);
                chunk.setDocumentId(record.getId());
                chunk.setFileName(record.getOriginalFileName());
                chunk.setParagraphNo(fragment.getParagraphNo());
                chunk.setChunkNo(fragment.getChunkNo());
                chunk.setChunkText(fragment.getContent());
                chunk.setIndexStatus(DocumentIndexStatus.PENDING.name());
                documentChunkMapper.insert(chunk);
                createdChunkIds.add(chunk.getId());

                Map<String, Object> payload = new HashMap<>();
                payload.put("knowledgeBaseId", knowledgeBaseId);
                payload.put("documentId", record.getId());
                payload.put("fileName", record.getOriginalFileName());
                payload.put("fileType", record.getFileType());
                payload.put("paragraphNo", fragment.getParagraphNo());
                payload.put("chunkNo", fragment.getChunkNo());
                payload.put("chunkText", fragment.getContent());
                points.add(new QdrantClient.QdrantPoint(chunk.getId(), embeddings.get(index), payload));
            }

            qdrantClient.upsert(points);
            for (Long chunkId : createdChunkIds) {
                DocumentChunk updateChunk = new DocumentChunk();
                updateChunk.setId(chunkId);
                updateChunk.setVectorId(String.valueOf(chunkId));
                updateChunk.setIndexStatus(DocumentIndexStatus.INDEXED.name());
                documentChunkMapper.updateById(updateChunk);
            }

            DocumentRecord updateRecord = new DocumentRecord();
            updateRecord.setId(record.getId());
            updateRecord.setParseStatus(DocumentParseStatus.PARSED.name());
            updateRecord.setIndexStatus(DocumentIndexStatus.INDEXED.name());
            updateRecord.setChunkCount(fragments.size());
            updateRecord.setErrorMessage(null);
            documentRecordMapper.updateById(updateRecord);
            return get(record.getId());
        } catch (Exception exception) {
            rollbackChunks(createdChunkIds);

            DocumentRecord failedRecord = new DocumentRecord();
            failedRecord.setId(record.getId());
            failedRecord.setParseStatus(parseDone ? DocumentParseStatus.PARSED.name() : DocumentParseStatus.PARSE_FAILED.name());
            failedRecord.setIndexStatus(parseDone ? DocumentIndexStatus.INDEX_FAILED.name() : DocumentIndexStatus.PENDING.name());
            failedRecord.setErrorMessage(exception.getMessage());
            documentRecordMapper.updateById(failedRecord);

            if (!parseDone) {
                throw exception instanceof BusinessException businessException
                        ? businessException
                        : new BusinessException(ErrorCode.DOCUMENT_PARSE_ERROR, exception.getMessage());
            }
            throw exception instanceof BusinessException businessException
                    ? businessException
                    : new BusinessException(ErrorCode.EMBEDDING_ERROR, exception.getMessage());
        }
    }

    @Override
    public List<DocumentDTO> list(Long knowledgeBaseId, String parseStatus, String indexStatus) {
        LambdaQueryWrapper<DocumentRecord> wrapper = Wrappers.lambdaQuery(DocumentRecord.class)
                .orderByDesc(DocumentRecord::getCreatedAt);
        if (knowledgeBaseId != null) {
            wrapper.eq(DocumentRecord::getKnowledgeBaseId, knowledgeBaseId);
        }
        if (parseStatus != null && !parseStatus.isBlank()) {
            wrapper.eq(DocumentRecord::getParseStatus, parseStatus);
        }
        if (indexStatus != null && !indexStatus.isBlank()) {
            wrapper.eq(DocumentRecord::getIndexStatus, indexStatus);
        }
        return documentRecordMapper.selectList(wrapper).stream().map(this::toDto).toList();
    }

    @Override
    public DocumentDTO get(Long documentId) {
        DocumentRecord record = documentRecordMapper.selectById(documentId);
        if (record == null) {
            throw new BusinessException(ErrorCode.DOCUMENT_NOT_FOUND);
        }
        return toDto(record);
    }

    @Override
    public void delete(Long documentId) {
        DocumentRecord record = documentRecordMapper.selectById(documentId);
        if (record == null) {
            throw new BusinessException(ErrorCode.DOCUMENT_NOT_FOUND);
        }
        doDelete(record);
    }

    @Override
    public void deleteFromKnowledgeBase(Long knowledgeBaseId, Long documentId) {
        knowledgeBaseService.getByIdOrThrow(knowledgeBaseId);
        DocumentRecord record = documentRecordMapper.selectById(documentId);
        if (record == null) {
            throw new BusinessException(ErrorCode.DOCUMENT_NOT_FOUND);
        }
        if (!knowledgeBaseId.equals(record.getKnowledgeBaseId())) {
            throw new BusinessException(ErrorCode.INVALID_OPERATION, "文档不属于当前知识库");
        }
        doDelete(record);
    }

    private void doDelete(DocumentRecord record) {
        List<DocumentChunk> chunks = documentChunkMapper.selectList(new LambdaQueryWrapper<DocumentChunk>()
                .eq(DocumentChunk::getDocumentId, record.getId()));
        List<Long> pointIds = chunks.stream().map(DocumentChunk::getId).toList();
        qdrantClient.deletePoints(pointIds);
        documentChunkMapper.delete(new LambdaUpdateWrapper<DocumentChunk>()
                .eq(DocumentChunk::getDocumentId, record.getId()));
        documentRecordMapper.deleteById(record.getId());
        fileStorageService.deleteQuietly(Path.of(record.getStoragePath()));
    }

    private void rollbackChunks(List<Long> createdChunkIds) {
        if (createdChunkIds.isEmpty()) {
            return;
        }
        try {
            qdrantClient.deletePoints(createdChunkIds);
        } catch (Exception ignored) {
        }
        documentChunkMapper.delete(new LambdaQueryWrapper<DocumentChunk>()
                .in(DocumentChunk::getId, createdChunkIds));
    }

    private DocumentDTO toDto(DocumentRecord record) {
        DocumentDTO dto = new DocumentDTO();
        BeanUtils.copyProperties(record, dto);
        return dto;
    }
}
