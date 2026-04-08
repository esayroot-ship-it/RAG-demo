package com.example.rag.common;

import lombok.Getter;

/**
 * 统一错误码定义。
 */
@Getter
public enum ErrorCode {

    SUCCESS("0", "success"),
    BAD_REQUEST("400", "请求参数不合法"),
    NOT_FOUND("404", "资源不存在"),
    INTERNAL_ERROR("500", "系统异常"),
    FILE_TYPE_UNSUPPORTED("1001", "暂不支持的文件类型"),
    DOCUMENT_PARSE_ERROR("1002", "文档解析失败"),
    EMBEDDING_ERROR("1003", "向量化失败"),
    QDRANT_ERROR("1004", "向量库操作失败"),
    MODEL_API_ERROR("1005", "大模型调用失败"),
    FILE_STORAGE_ERROR("1006", "文件存储失败"),
    KNOWLEDGE_BASE_NOT_FOUND("1007", "知识库不存在"),
    DOCUMENT_NOT_FOUND("1008", "文档不存在"),
    SESSION_NOT_FOUND("1009", "会话不存在"),
    INVALID_OPERATION("1010", "当前操作不允许执行");

    private final String code;

    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
