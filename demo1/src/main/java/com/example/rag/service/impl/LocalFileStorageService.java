package com.example.rag.service.impl;

import com.example.rag.common.BusinessException;
import com.example.rag.common.ErrorCode;
import com.example.rag.config.RagProperties;
import com.example.rag.service.FileStorageService;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * 基于本地磁盘的文件存储实现。
 */
@Service
public class LocalFileStorageService implements FileStorageService {

    private final RagProperties ragProperties;

    public LocalFileStorageService(RagProperties ragProperties) {
        this.ragProperties = ragProperties;
    }

    @Override
    public StoredFile save(Long knowledgeBaseId, MultipartFile file) {
        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null || originalFileName.isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "文件名不能为空");
        }
        String fileType = extractFileType(originalFileName);
        Path directory = Path.of(ragProperties.getStorage().getUploadDir(), String.valueOf(knowledgeBaseId));
        String storedFileName = System.currentTimeMillis() + "-" + UUID.randomUUID().toString().replace("-", "") + "." + fileType;
        Path targetPath = directory.resolve(storedFileName);
        try {
            Files.createDirectories(directory);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
            String fileHash;
            try (InputStream inputStream = Files.newInputStream(targetPath)) {
                fileHash = DigestUtils.md5DigestAsHex(inputStream);
            }
            return new StoredFile(storedFileName, originalFileName, fileType, file.getSize(), fileHash, targetPath.toAbsolutePath());
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.FILE_STORAGE_ERROR, "文件保存失败: " + exception.getMessage());
        }
    }

    @Override
    public void deleteQuietly(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
        }
    }

    private String extractFileType(String fileName) {
        int index = fileName.lastIndexOf('.');
        if (index < 0 || index == fileName.length() - 1) {
            throw new BusinessException(ErrorCode.FILE_TYPE_UNSUPPORTED, "文件必须包含扩展名");
        }
        String fileType = fileName.substring(index + 1).toLowerCase(Locale.ROOT);
        if (!List.of("pdf", "docx", "txt", "md").contains(fileType)) {
            throw new BusinessException(ErrorCode.FILE_TYPE_UNSUPPORTED, "不支持的文件类型: " + fileType);
        }
        return fileType;
    }
}
