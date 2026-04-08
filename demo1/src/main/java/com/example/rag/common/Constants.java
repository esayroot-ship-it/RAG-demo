package com.example.rag.common;

/**
 * 业务常量定义。
 */
public final class Constants {

    public static final String DEFAULT_CHAT_MODEL = "deepseek-chat";
    public static final String DEFAULT_EMBEDDING_MODEL = "BAAI/bge-m3";
    public static final String DEFAULT_QDRANT_COLLECTION = "rag_document_chunk";
    public static final int DEFAULT_CHAT_HISTORY_LIMIT = 10;

    private Constants() {
    }
}
