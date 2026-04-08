package com.example.rag.client;

import com.example.rag.common.BusinessException;
import com.example.rag.common.ErrorCode;
import com.example.rag.config.RagProperties;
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
 * SiliconFlow Embedding API 客户端。
 */
@Component
public class SiliconFlowClient {

    private final RestClient restClient;
    private final RagProperties ragProperties;

    public SiliconFlowClient(RestClient restClient, RagProperties ragProperties) {
        this.restClient = restClient;
        this.ragProperties = ragProperties;
    }

    public List<List<Double>> embed(List<String> texts) {
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("model", ragProperties.getSiliconFlow().getModel());
            request.put("input", texts);
            request.put("encoding_format", "float");
            request.put("dimensions", ragProperties.getSiliconFlow().getDimensions());

            JsonNode body = restClient.post()
                    .uri(ragProperties.getSiliconFlow().getBaseUrl() + "/v1/embeddings")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + ragProperties.getSiliconFlow().getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(JsonNode.class);

            List<List<Double>> result = new ArrayList<>();
            JsonNode dataNode = body.path("data");
            if (!dataNode.isArray()) {
                throw new BusinessException(ErrorCode.EMBEDDING_ERROR, "Embedding 返回结构异常");
            }
            for (JsonNode item : dataNode) {
                List<Double> embedding = new ArrayList<>();
                for (JsonNode value : item.path("embedding")) {
                    embedding.add(value.asDouble());
                }
                result.add(embedding);
            }
            return result;
        } catch (RestClientResponseException exception) {
            throw new BusinessException(ErrorCode.EMBEDDING_ERROR, "Embedding 调用失败: " + exception.getResponseBodyAsString());
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.EMBEDDING_ERROR, "Embedding 调用失败: " + exception.getMessage());
        }
    }
}
