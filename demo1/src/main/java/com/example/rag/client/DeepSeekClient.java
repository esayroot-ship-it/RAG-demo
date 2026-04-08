package com.example.rag.client;

import com.example.rag.common.BusinessException;
import com.example.rag.common.ErrorCode;
import com.example.rag.config.RagProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * DeepSeek 官方 API 客户端，支持同步和流式对话。
 */
@Component
public class DeepSeekClient {

    private final RestClient restClient;
    private final RagProperties ragProperties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public DeepSeekClient(RestClient restClient, RagProperties ragProperties, ObjectMapper objectMapper, HttpClient httpClient) {
        this.restClient = restClient;
        this.ragProperties = ragProperties;
        this.objectMapper = objectMapper;
        this.httpClient = httpClient;
    }

    public String chat(List<ChatMessagePayload> messages) {
        try {
            JsonNode body = restClient.post()
                    .uri(ragProperties.getDeepSeek().getBaseUrl() + "/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + ragProperties.getDeepSeek().getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(buildRequest(messages, false))
                    .retrieve()
                    .body(JsonNode.class);
            JsonNode contentNode = body.path("choices").path(0).path("message").path("content");
            if (contentNode.isMissingNode() || contentNode.isNull()) {
                throw new BusinessException(ErrorCode.MODEL_API_ERROR, "DeepSeek 返回内容为空");
            }
            return contentNode.asText();
        } catch (RestClientResponseException exception) {
            throw new BusinessException(ErrorCode.MODEL_API_ERROR, "DeepSeek 调用失败: " + exception.getResponseBodyAsString());
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.MODEL_API_ERROR, "DeepSeek 调用失败: " + exception.getMessage());
        }
    }

    public void streamChat(List<ChatMessagePayload> messages, Consumer<String> deltaConsumer) {
        try {
            String requestBody = objectMapper.writeValueAsString(buildRequest(messages, true));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ragProperties.getDeepSeek().getBaseUrl() + "/chat/completions"))
                    .timeout(Duration.ofMinutes(2))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + ragProperties.getDeepSeek().getApiKey())
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<java.io.InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() >= 400) {
                String errorBody = new String(response.body().readAllBytes(), StandardCharsets.UTF_8);
                throw new BusinessException(ErrorCode.MODEL_API_ERROR, "DeepSeek 流式调用失败: " + errorBody);
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.body(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank() || !line.startsWith("data:")) {
                        continue;
                    }
                    String data = line.substring(5).trim();
                    if ("[DONE]".equals(data)) {
                        break;
                    }
                    JsonNode eventNode = objectMapper.readTree(data);
                    JsonNode contentNode = eventNode.path("choices").path(0).path("delta").path("content");
                    if (!contentNode.isMissingNode() && !contentNode.isNull()) {
                        deltaConsumer.accept(contentNode.asText());
                    }
                }
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException(ErrorCode.MODEL_API_ERROR, "DeepSeek 流式调用被中断: " + exception.getMessage());
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.MODEL_API_ERROR, "DeepSeek 流式调用失败: " + exception.getMessage());
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.MODEL_API_ERROR, "DeepSeek 流式调用失败: " + exception.getMessage());
        }
    }

    private Map<String, Object> buildRequest(List<ChatMessagePayload> messages, boolean stream) {
        Map<String, Object> request = new HashMap<>();
        request.put("model", ragProperties.getDeepSeek().getModel());
        request.put("messages", messages);
        request.put("temperature", ragProperties.getDeepSeek().getTemperature());
        request.put("max_tokens", ragProperties.getDeepSeek().getMaxTokens());
        request.put("stream", stream);
        return request;
    }

    /**
     * OpenAI 兼容格式的消息结构。
     */
    public record ChatMessagePayload(String role, String content) {
    }
}
