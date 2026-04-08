package com.example.rag.rag.cleaner;

/**
 * 文本清洗接口，后续替换算法时只需替换实现类。
 */
public interface TextCleaner {

    String clean(String rawText);
}
