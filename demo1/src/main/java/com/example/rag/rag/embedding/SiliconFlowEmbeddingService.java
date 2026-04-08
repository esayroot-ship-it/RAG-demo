package com.example.rag.rag.embedding;

import com.example.rag.client.SiliconFlowClient;
import com.example.rag.config.RagProperties;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 基于 SiliconFlow Embedding API 的向量化服务。
 */
@Service
public class SiliconFlowEmbeddingService implements EmbeddingService {

    private final SiliconFlowClient siliconFlowClient;
    private final int batchSize;

    public SiliconFlowEmbeddingService(SiliconFlowClient siliconFlowClient, RagProperties ragProperties) {
        this.siliconFlowClient = siliconFlowClient;
        this.batchSize = ragProperties.getSiliconFlow().getBatchSize();
    }

    @Override
    public List<List<Double>> embedTexts(List<String> texts) {
        if (texts == null || texts.isEmpty()) {
            return List.of();
        }

        List<List<Double>> results = new ArrayList<>();
        for (int start = 0; start < texts.size(); start += batchSize) {
            int end = Math.min(start + batchSize, texts.size());
            results.addAll(siliconFlowClient.embed(texts.subList(start, end)));
        }
        return results;
    }

    @Override
    public List<Double> embedQuery(String text) {
        return siliconFlowClient.embed(List.of(text)).getFirst();
    }
}
