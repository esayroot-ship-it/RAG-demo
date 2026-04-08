package com.example.rag.service;

import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;

/**
 * 本地文件存储服务。
 */
public interface FileStorageService {

    StoredFile save(Long knowledgeBaseId, MultipartFile file);

    void deleteQuietly(Path path);

    /**
     * 本地存储结果。
     */
    record StoredFile(
            String storedFileName,
            String originalFileName,
            String fileType,
            long fileSize,
            String fileHash,
            Path storagePath
    ) {
    }
}
