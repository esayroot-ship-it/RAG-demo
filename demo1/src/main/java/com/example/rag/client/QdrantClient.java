package com.example.rag.client;

import com.example.rag.common.BusinessException;
import com.example.rag.common.ErrorCode;
import com.example.rag.config.RagProperties;
import com.example.rag.rag.retriever.RetrievedChunk;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Qdrant REST 客户端。
 */
@Component
public class QdrantClient {

    private final RestClient restClient;
    private final RagProperties ragProperties;

    public QdrantClient(RestClient restClient, RagProperties ragProperties) {
        this.restClient = restClient;
        this.ragProperties = ragProperties;
    }

    public void ensureCollection() {
        try {
            Map<String, Object> vectors = new HashMap<>();
            vectors.put("size", ragProperties.getQdrant().getVectorSize());
            vectors.put("distance", ragProperties.getQdrant().getDistance());

            Map<String, Object> request = new HashMap<>();
            request.put("vectors", vectors);

            restClient.put()
                    .uri(ragProperties.getQdrant().getBaseUrl() + "/collections/" + ragProperties.getQdrant().getCollection())
                    .headers(this::applyHeaders)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 409) {
                return;
            }
            throw new BusinessException(ErrorCode.QDRANT_ERROR, "创建 Qdrant 集合失败: " + exception.getResponseBodyAsString());
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.QDRANT_ERROR, "创建 Qdrant 集合失败: " + exception.getMessage());
        }
    }

    public void upsert(List<QdrantPoint> points) {
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("points", points);
            restClient.put()
                    .uri(ragProperties.getQdrant().getBaseUrl() + "/collections/" + ragProperties.getQdrant().getCollection() + "/points?wait=true")
                    .headers(this::applyHeaders)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            throw new BusinessException(ErrorCode.QDRANT_ERROR, "写入 Qdrant 失败: " + exception.getResponseBodyAsString());
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.QDRANT_ERROR, "写入 Qdrant 失败: " + exception.getMessage());
        }
    }

    public List<RetrievedChunk> search(Long knowledgeBaseId, List<Double> vector, Integer topK) {
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("vector", vector);
            request.put("limit", topK);
            request.put("with_payload", true);
            request.put("filter", Map.of(
                    "must", List.of(
                            Map.of(
                                    "key", "knowledgeBaseId",
                                    "match", Map.of("value", knowledgeBaseId)
                            )
                    )
            ));

            JsonNode body = restClient.post()
                    .uri(ragProperties.getQdrant().getBaseUrl() + "/collections/" + ragProperties.getQdrant().getCollection() + "/points/search")
                    .headers(this::applyHeaders)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(JsonNode.class);

            JsonNode resultNode = body.path("result");
            List<RetrievedChunk> result = new ArrayList<>();
            if (!resultNode.isArray()) {
                return result;
            }
            for (JsonNode item : resultNode) {
                JsonNode payload = item.path("payload");
                result.add(RetrievedChunk.builder()
                        .documentId(payload.path("documentId").isNumber() ? payload.path("documentId").asLong() : null)
                        .fileName(payload.path("fileName").asText())
                        .paragraphNo(payload.path("paragraphNo").isNumber() ? payload.path("paragraphNo").asInt() : null)
                        .chunkNo(payload.path("chunkNo").isNumber() ? payload.path("chunkNo").asInt() : null)
                        .chunkText(payload.path("chunkText").asText())
                        .score(item.path("score").asDouble())
                        .build());
            }
            return result;
        } catch (RestClientResponseException exception) {
            throw new BusinessException(ErrorCode.QDRANT_ERROR, "检索 Qdrant 失败: " + exception.getResponseBodyAsString());
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.QDRANT_ERROR, "检索 Qdrant 失败: " + exception.getMessage());
        }
    }

    public void deletePoints(List<Long> pointIds) {
        if (pointIds == null || pointIds.isEmpty()) {
            return;
        }
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("points", pointIds);
            restClient.post()
                    .uri(ragProperties.getQdrant().getBaseUrl() + "/collections/" + ragProperties.getQdrant().getCollection() + "/points/delete?wait=true")
                    .headers(this::applyHeaders)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            throw new BusinessException(ErrorCode.QDRANT_ERROR, "删除 Qdrant 向量失败: " + exception.getResponseBodyAsString());
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.QDRANT_ERROR, "删除 Qdrant 向量失败: " + exception.getMessage());
        }
    }

    private void applyHeaders(HttpHeaders headers) {
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (ragProperties.getQdrant().getApiKey() != null && !ragProperties.getQdrant().getApiKey().isBlank()) {
            headers.set("api-key", ragProperties.getQdrant().getApiKey());
        }
    }

    /**
     * Qdrant Point 请求结构。
     */
    public record QdrantPoint(Object id, List<Double> vector, Map<String, Object> payload) {
    }
}
