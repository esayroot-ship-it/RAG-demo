package com.example.rag.rag.embedding;

import java.util.List;

/**
 * 文本向量化服务接口。
 */
public interface EmbeddingService {

    List<List<Double>> embedTexts(List<String> texts);

    List<Double> embedQuery(String text);
}
