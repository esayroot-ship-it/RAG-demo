package com.example.rag.rag.retriever;

import com.example.rag.client.QdrantClient;
import com.example.rag.rag.embedding.EmbeddingService;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * RAG 检索器，负责问题向量化与向量召回。
 */
@Component
public class KnowledgeRetriever {

    private final EmbeddingService embeddingService;
    private final QdrantClient qdrantClient;

    public KnowledgeRetriever(EmbeddingService embeddingService, QdrantClient qdrantClient) {
        this.embeddingService = embeddingService;
        this.qdrantClient = qdrantClient;
    }

    public List<RetrievedChunk> retrieve(Long knowledgeBaseId, String question, int topK) {
        List<Double> vector = embeddingService.embedQuery(question);
        return qdrantClient.search(knowledgeBaseId, vector, topK);
    }
}
