package com.example.rag.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.rag.client.DeepSeekClient;
import com.example.rag.common.BusinessException;
import com.example.rag.common.Constants;
import com.example.rag.common.ErrorCode;
import com.example.rag.config.RagProperties;
import com.example.rag.dto.chat.ChatAnswerDTO;
import com.example.rag.dto.chat.ChatMessageDTO;
import com.example.rag.dto.chat.ChatRequest;
import com.example.rag.dto.chat.ChatSessionDTO;
import com.example.rag.dto.chat.ChatStreamEventDTO;
import com.example.rag.dto.chat.CreateSessionRequest;
import com.example.rag.dto.chat.SourceChunkDTO;
import com.example.rag.entity.ChatMessage;
import com.example.rag.entity.ChatSession;
import com.example.rag.enums.ChatMessageRole;
import com.example.rag.mapper.ChatMessageMapper;
import com.example.rag.mapper.ChatSessionMapper;
import com.example.rag.rag.prompt.PromptBuilder;
import com.example.rag.rag.retriever.KnowledgeRetriever;
import com.example.rag.rag.retriever.RetrievedChunk;
import com.example.rag.service.ChatService;
import com.example.rag.service.KnowledgeBaseService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;

/**
 * 对话服务实现，支持普通问答与流式问答。
 */
@Service
public class ChatServiceImpl implements ChatService {

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final KnowledgeBaseService knowledgeBaseService;
    private final KnowledgeRetriever knowledgeRetriever;
    private final PromptBuilder promptBuilder;
    private final DeepSeekClient deepSeekClient;
    private final RagProperties ragProperties;
    private final ObjectMapper objectMapper;
    private final Executor ragTaskExecutor;

    public ChatServiceImpl(
            ChatSessionMapper chatSessionMapper,
            ChatMessageMapper chatMessageMapper,
            KnowledgeBaseService knowledgeBaseService,
            KnowledgeRetriever knowledgeRetriever,
            PromptBuilder promptBuilder,
            DeepSeekClient deepSeekClient,
            RagProperties ragProperties,
            ObjectMapper objectMapper,
            Executor ragTaskExecutor
    ) {
        this.chatSessionMapper = chatSessionMapper;
        this.chatMessageMapper = chatMessageMapper;
        this.knowledgeBaseService = knowledgeBaseService;
        this.knowledgeRetriever = knowledgeRetriever;
        this.promptBuilder = promptBuilder;
        this.deepSeekClient = deepSeekClient;
        this.ragProperties = ragProperties;
        this.objectMapper = objectMapper;
        this.ragTaskExecutor = ragTaskExecutor;
    }

    @Override
    public ChatSessionDTO createSession(CreateSessionRequest request) {
        if (request.getKnowledgeBaseId() != null) {
            knowledgeBaseService.getByIdOrThrow(request.getKnowledgeBaseId());
        }
        ChatSession session = new ChatSession();
        session.setTitle(request.getTitle() == null || request.getTitle().isBlank() ? "新会话" : request.getTitle());
        session.setKnowledgeBaseId(request.getKnowledgeBaseId());
        chatSessionMapper.insert(session);
        return toSessionDto(session);
    }

    @Override
    public List<ChatSessionDTO> listSessions() {
        List<ChatSession> sessions = chatSessionMapper.selectList(new LambdaQueryWrapper<ChatSession>()
                .orderByDesc(ChatSession::getUpdatedAt));
        return sessions.stream().map(this::toSessionDto).toList();
    }

    @Override
    public List<ChatMessageDTO> listMessages(Long sessionId) {
        getSessionOrThrow(sessionId);
        return chatMessageMapper.selectList(new LambdaQueryWrapper<ChatMessage>()
                        .eq(ChatMessage::getSessionId, sessionId)
                        .orderByAsc(ChatMessage::getCreatedAt))
                .stream()
                .map(this::toMessageDto)
                .toList();
    }

    @Override
    public ChatAnswerDTO chat(ChatRequest request) {
        return chat(null, request);
    }

    @Override
    public ChatAnswerDTO chat(Long sessionId, ChatRequest request) {
        ChatSession session = getOrCreateSession(sessionId, request);
        List<ChatMessage> history = loadHistory(session.getId());
        ChatMessage userMessage = saveMessage(session.getId(), ChatMessageRole.USER, request.getQuestion(), request.getUseRag(), null);
        updateSessionTitleIfNecessary(session, request.getQuestion());

        boolean ragEnabled = Boolean.TRUE.equals(request.getUseRag());
        List<RetrievedChunk> retrievedChunks = ragEnabled ? retrieveChunks(session, request) : List.of();
        List<DeepSeekClient.ChatMessagePayload> messages = promptBuilder.buildMessages(
                history,
                request.getQuestion(),
                ragEnabled,
                retrievedChunks
        );

        String answer = deepSeekClient.chat(messages);
        ChatMessage assistantMessage = saveAssistantMessage(session.getId(), ragEnabled, answer, retrievedChunks);
        touchSession(session);

        ChatAnswerDTO response = new ChatAnswerDTO();
        response.setSessionId(session.getId());
        response.setAssistantMessageId(assistantMessage.getId());
        response.setRagEnabled(ragEnabled);
        response.setAnswer(answer);
        response.setSources(toSourceDtos(retrievedChunks));
        return response;
    }

    @Override
    public SseEmitter streamChat(ChatRequest request) {
        return streamChat(null, request);
    }

    @Override
    public SseEmitter streamChat(Long sessionId, ChatRequest request) {
        ChatSession session = getOrCreateSession(sessionId, request);
        SseEmitter emitter = new SseEmitter(0L);
        ragTaskExecutor.execute(() -> doStreamChat(emitter, session, request));
        return emitter;
    }

    @Override
    public void deleteSession(Long sessionId) {
        getSessionOrThrow(sessionId);
        chatMessageMapper.delete(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId));
        chatSessionMapper.deleteById(sessionId);
    }

    private void doStreamChat(SseEmitter emitter, ChatSession session, ChatRequest request) {
        try {
            List<ChatMessage> history = loadHistory(session.getId());
            ChatMessage userMessage = saveMessage(session.getId(), ChatMessageRole.USER, request.getQuestion(), request.getUseRag(), null);
            updateSessionTitleIfNecessary(session, request.getQuestion());

            boolean ragEnabled = Boolean.TRUE.equals(request.getUseRag());
            List<RetrievedChunk> retrievedChunks = ragEnabled ? retrieveChunks(session, request) : List.of();
            sendEvent(emitter, "start", buildStartEvent(session.getId(), userMessage.getId(), retrievedChunks));

            List<DeepSeekClient.ChatMessagePayload> messages = promptBuilder.buildMessages(
                    history,
                    request.getQuestion(),
                    ragEnabled,
                    retrievedChunks
            );

            StringBuilder answerBuilder = new StringBuilder();
            deepSeekClient.streamChat(messages, delta -> {
                answerBuilder.append(delta);
                sendEvent(emitter, "delta", buildDeltaEvent(session.getId(), delta));
            });

            ChatMessage assistantMessage = saveAssistantMessage(session.getId(), ragEnabled, answerBuilder.toString(), retrievedChunks);
            touchSession(session);
            sendEvent(emitter, "done", buildDoneEvent(session.getId(), assistantMessage.getId(), answerBuilder.toString(), retrievedChunks));
            emitter.complete();
        } catch (Exception exception) {
            sendEvent(emitter, "error", buildErrorEvent(session.getId(), exception.getMessage()));
            emitter.completeWithError(exception);
        }
    }

    private ChatSession getSessionOrThrow(Long sessionId) {
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null) {
            throw new BusinessException(ErrorCode.SESSION_NOT_FOUND);
        }
        return session;
    }

    private ChatSession getOrCreateSession(Long sessionId, ChatRequest request) {
        if (sessionId != null && sessionId > 0) {
            ChatSession session = chatSessionMapper.selectById(sessionId);
            if (session != null) {
                return session;
            }
        }
        return createAutoSession(request);
    }

    private ChatSession createAutoSession(ChatRequest request) {
        if (request.getKnowledgeBaseId() != null) {
            knowledgeBaseService.getByIdOrThrow(request.getKnowledgeBaseId());
        }
        ChatSession session = new ChatSession();
        session.setTitle("新会话");
        session.setKnowledgeBaseId(request.getKnowledgeBaseId());
        chatSessionMapper.insert(session);
        return session;
    }

    private List<ChatMessage> loadHistory(Long sessionId) {
        List<ChatMessage> messages = chatMessageMapper.selectList(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId)
                .orderByDesc(ChatMessage::getCreatedAt)
                .last("limit " + Constants.DEFAULT_CHAT_HISTORY_LIMIT));
        List<ChatMessage> history = new ArrayList<>(messages);
        Collections.reverse(history);
        return history;
    }

    private List<RetrievedChunk> retrieveChunks(ChatSession session, ChatRequest request) {
        Long knowledgeBaseId = resolveKnowledgeBaseId(session, request);
        int topK = Objects.requireNonNullElse(request.getTopK(), ragProperties.getRetrieval().getTopK());
        return knowledgeRetriever.retrieve(knowledgeBaseId, request.getQuestion(), topK);
    }

    private Long resolveKnowledgeBaseId(ChatSession session, ChatRequest request) {
        Long knowledgeBaseId = request.getKnowledgeBaseId() != null ? request.getKnowledgeBaseId() : session.getKnowledgeBaseId();
        if (knowledgeBaseId == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "启用 RAG 时必须提供知识库 ID");
        }
        knowledgeBaseService.getByIdOrThrow(knowledgeBaseId);
        return knowledgeBaseId;
    }

    private ChatMessage saveMessage(Long sessionId, ChatMessageRole role, String content, Boolean ragEnabled, String sourceChunksJson) {
        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setRole(role.name());
        message.setContent(content);
        message.setRagEnabled(ragEnabled);
        message.setModelName(role == ChatMessageRole.ASSISTANT ? ragProperties.getDeepSeek().getModel() : null);
        message.setSourceChunksJson(sourceChunksJson);
        chatMessageMapper.insert(message);
        return message;
    }

    private ChatMessage saveAssistantMessage(Long sessionId, boolean ragEnabled, String answer, List<RetrievedChunk> retrievedChunks) {
        return saveMessage(sessionId, ChatMessageRole.ASSISTANT, answer, ragEnabled, writeSources(retrievedChunks));
    }

    private String writeSources(List<RetrievedChunk> retrievedChunks) {
        try {
            return objectMapper.writeValueAsString(toSourceDtos(retrievedChunks));
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "来源片段序列化失败: " + exception.getMessage());
        }
    }

    private void updateSessionTitleIfNecessary(ChatSession session, String question) {
        if (session.getTitle() != null && !"新会话".equals(session.getTitle())) {
            return;
        }
        String title = question.length() > 20 ? question.substring(0, 20) : question;
        session.setTitle(title);
        chatSessionMapper.updateById(session);
    }

    private void touchSession(ChatSession session) {
        session.setUpdatedAt(LocalDateTime.now());
        chatSessionMapper.updateById(session);
    }

    private ChatSessionDTO toSessionDto(ChatSession session) {
        ChatSessionDTO dto = new ChatSessionDTO();
        BeanUtils.copyProperties(session, dto);
        Long messageCount = chatMessageMapper.selectCount(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, session.getId()));
        dto.setMessageCount(messageCount);

        ChatMessage lastMessage = chatMessageMapper.selectOne(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, session.getId())
                .orderByDesc(ChatMessage::getCreatedAt)
                .last("limit 1"));
        if (lastMessage != null) {
            String preview = lastMessage.getContent();
            dto.setLastMessagePreview(preview.length() > 50 ? preview.substring(0, 50) : preview);
            dto.setLastMessageTime(lastMessage.getCreatedAt());
        }
        return dto;
    }

    private ChatMessageDTO toMessageDto(ChatMessage message) {
        ChatMessageDTO dto = new ChatMessageDTO();
        BeanUtils.copyProperties(message, dto);
        dto.setSourceChunks(parseSources(message.getSourceChunksJson()));
        return dto;
    }

    private List<SourceChunkDTO> toSourceDtos(List<RetrievedChunk> retrievedChunks) {
        if (retrievedChunks == null || retrievedChunks.isEmpty()) {
            return List.of();
        }
        return retrievedChunks.stream().map(item -> {
            SourceChunkDTO dto = new SourceChunkDTO();
            dto.setDocumentId(item.getDocumentId());
            dto.setFileName(item.getFileName());
            dto.setParagraphNo(item.getParagraphNo());
            dto.setChunkNo(item.getChunkNo());
            dto.setChunkText(item.getChunkText());
            dto.setScore(item.getScore());
            return dto;
        }).toList();
    }

    private List<SourceChunkDTO> parseSources(String sourceChunksJson) {
        if (sourceChunksJson == null || sourceChunksJson.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(sourceChunksJson, new TypeReference<>() {
            });
        } catch (JsonProcessingException exception) {
            return List.of();
        }
    }

    private ChatStreamEventDTO buildStartEvent(Long sessionId, Long userMessageId, List<RetrievedChunk> retrievedChunks) {
        ChatStreamEventDTO event = new ChatStreamEventDTO();
        event.setEvent("start");
        event.setSessionId(sessionId);
        event.setUserMessageId(userMessageId);
        event.setSources(toSourceDtos(retrievedChunks));
        event.setDone(false);
        return event;
    }

    private ChatStreamEventDTO buildDeltaEvent(Long sessionId, String delta) {
        ChatStreamEventDTO event = new ChatStreamEventDTO();
        event.setEvent("delta");
        event.setSessionId(sessionId);
        event.setContent(delta);
        event.setDone(false);
        return event;
    }

    private ChatStreamEventDTO buildDoneEvent(Long sessionId, Long assistantMessageId, String answer, List<RetrievedChunk> retrievedChunks) {
        ChatStreamEventDTO event = new ChatStreamEventDTO();
        event.setEvent("done");
        event.setSessionId(sessionId);
        event.setAssistantMessageId(assistantMessageId);
        event.setContent(answer);
        event.setSources(toSourceDtos(retrievedChunks));
        event.setDone(true);
        return event;
    }

    private ChatStreamEventDTO buildErrorEvent(Long sessionId, String errorMessage) {
        ChatStreamEventDTO event = new ChatStreamEventDTO();
        event.setEvent("error");
        event.setSessionId(sessionId);
        event.setDone(true);
        event.setErrorMessage(errorMessage);
        return event;
    }

    private void sendEvent(SseEmitter emitter, String name, ChatStreamEventDTO data) {
        try {
            emitter.send(SseEmitter.event().name(name).data(data));
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "SSE 事件发送失败: " + exception.getMessage());
        }
    }
}
