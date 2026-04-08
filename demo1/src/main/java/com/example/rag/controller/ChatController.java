package com.example.rag.controller;

import com.example.rag.common.ApiResponse;
import com.example.rag.dto.chat.ChatAnswerDTO;
import com.example.rag.dto.chat.ChatMessageDTO;
import com.example.rag.dto.chat.ChatRequest;
import com.example.rag.dto.chat.ChatSessionDTO;
import com.example.rag.dto.chat.CreateSessionRequest;
import com.example.rag.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * 对话与会话管理接口。
 */
@Validated
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * 创建新的聊天会话。
     */
    @PostMapping("/sessions")
    public ApiResponse<ChatSessionDTO> createSession(@Valid @RequestBody CreateSessionRequest request) {
        return ApiResponse.success(chatService.createSession(request));
    }

    /**
     * 查询会话列表。
     */
    @GetMapping("/sessions")
    public ApiResponse<List<ChatSessionDTO>> listSessions() {
        return ApiResponse.success(chatService.listSessions());
    }

    /**
     * 查询某个会话下的消息详情。
     */
    @GetMapping("/sessions/{sessionId}/messages")
    public ApiResponse<List<ChatMessageDTO>> listMessages(@PathVariable Long sessionId) {
        return ApiResponse.success(chatService.listMessages(sessionId));
    }

    /**
     * 自动创建会话的同步问答接口。
     */
    @PostMapping("/messages")
    public ApiResponse<ChatAnswerDTO> chat(@Valid @RequestBody ChatRequest request) {
        return ApiResponse.success(chatService.chat(request));
    }

    /**
     * 同步问答接口。
     */
    @PostMapping("/sessions/{sessionId}/messages")
    public ApiResponse<ChatAnswerDTO> chatInSession(@PathVariable Long sessionId, @Valid @RequestBody ChatRequest request) {
        return ApiResponse.success(chatService.chat(sessionId, request));
    }

    /**
     * 自动创建会话的流式问答接口。
     */
    @PostMapping(value = "/messages/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(@Valid @RequestBody ChatRequest request) {
        return chatService.streamChat(request);
    }

    /**
     * 流式问答接口，基于 SSE 推送增量内容。
     */
    @PostMapping(value = "/sessions/{sessionId}/messages/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChatInSession(@PathVariable Long sessionId, @Valid @RequestBody ChatRequest request) {
        return chatService.streamChat(sessionId, request);
    }

    /**
     * 删除会话及其消息。
     */
    @DeleteMapping("/sessions/{sessionId}")
    public ApiResponse<Void> deleteSession(@PathVariable Long sessionId) {
        chatService.deleteSession(sessionId);
        return ApiResponse.success(null);
    }
}
