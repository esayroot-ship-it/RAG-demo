package com.example.rag.rag.prompt;

import com.example.rag.client.DeepSeekClient;
import com.example.rag.entity.ChatMessage;
import com.example.rag.enums.ChatMessageRole;
import com.example.rag.rag.retriever.RetrievedChunk;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Prompt 构建器，将历史消息与检索结果拼装为模型输入。
 */
@Component
public class PromptBuilder {

    public List<DeepSeekClient.ChatMessagePayload> buildMessages(
            List<ChatMessage> historyMessages,
            String question,
            boolean ragEnabled,
            List<RetrievedChunk> retrievedChunks
    ) {
        List<DeepSeekClient.ChatMessagePayload> messages = new ArrayList<>();
        messages.add(new DeepSeekClient.ChatMessagePayload("system", buildSystemPrompt(ragEnabled)));
        for (ChatMessage historyMessage : historyMessages) {
            messages.add(new DeepSeekClient.ChatMessagePayload(
                    historyMessage.getRole().equals(ChatMessageRole.USER.name()) ? "user" : "assistant",
                    historyMessage.getContent()
            ));
        }
        messages.add(new DeepSeekClient.ChatMessagePayload("user", buildUserPrompt(question, ragEnabled, retrievedChunks)));
        return messages;
    }

    private String buildSystemPrompt(boolean ragEnabled) {
        if (!ragEnabled) {
            return "你是一个中文助手，请基于多轮上下文准确回答用户问题。";
        }
        return """
                你是一个中文知识库问答助手。
                请优先基于提供的知识片段回答问题，不要编造未在上下文中出现的事实。
                如果知识片段不足以回答，请明确说明“根据当前知识库内容无法确认”，然后给出谨慎建议。
                """;
    }

    private String buildUserPrompt(String question, boolean ragEnabled, List<RetrievedChunk> retrievedChunks) {
        if (!ragEnabled || retrievedChunks == null || retrievedChunks.isEmpty()) {
            return question;
        }
        StringBuilder builder = new StringBuilder();
        builder.append("以下是从知识库中检索到的上下文片段：\n");
        for (int i = 0; i < retrievedChunks.size(); i++) {
            RetrievedChunk chunk = retrievedChunks.get(i);
            builder.append("[片段")
                    .append(i + 1)
                    .append("]")
                    .append(" 文件名: ")
                    .append(chunk.getFileName())
                    .append("，段落号: ")
                    .append(chunk.getParagraphNo())
                    .append("，切片号: ")
                    .append(chunk.getChunkNo())
                    .append("\n")
                    .append(chunk.getChunkText())
                    .append("\n\n");
        }
        builder.append("用户问题：").append(question).append("\n");
        builder.append("请结合上下文回答，并保持中文输出。");
        return builder.toString();
    }
}
