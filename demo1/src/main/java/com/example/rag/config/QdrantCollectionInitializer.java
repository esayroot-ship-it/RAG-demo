package com.example.rag.config;

import com.example.rag.client.QdrantClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 启动时自动确保 Qdrant 集合存在。
 */
@Slf4j
@Component
public class QdrantCollectionInitializer implements ApplicationRunner {

    private final RagProperties ragProperties;
    private final QdrantClient qdrantClient;

    public QdrantCollectionInitializer(RagProperties ragProperties, QdrantClient qdrantClient) {
        this.ragProperties = ragProperties;
        this.qdrantClient = qdrantClient;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!Boolean.TRUE.equals(ragProperties.getQdrant().getInitializeCollection())) {
            return;
        }
        try {
            qdrantClient.ensureCollection();
            log.info("Qdrant 集合初始化完成: {}", ragProperties.getQdrant().getCollection());
        } catch (Exception exception) {
            log.warn("Qdrant 集合初始化失败，可稍后手动重试: {}", exception.getMessage());
        }
    }
}
