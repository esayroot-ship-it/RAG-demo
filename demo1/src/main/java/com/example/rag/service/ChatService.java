package com.example.rag.service;

import com.example.rag.dto.chat.ChatAnswerDTO;
import com.example.rag.dto.chat.ChatMessageDTO;
import com.example.rag.dto.chat.ChatRequest;
import com.example.rag.dto.chat.ChatSessionDTO;
import com.example.rag.dto.chat.CreateSessionRequest;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * 对话服务。
 */
public interface ChatService {

    ChatSessionDTO createSession(CreateSessionRequest request);

    List<ChatSessionDTO> listSessions();

    List<ChatMessageDTO> listMessages(Long sessionId);

    ChatAnswerDTO chat(ChatRequest request);

    ChatAnswerDTO chat(Long sessionId, ChatRequest request);

    SseEmitter streamChat(ChatRequest request);

    SseEmitter streamChat(Long sessionId, ChatRequest request);

    void deleteSession(Long sessionId);
}
