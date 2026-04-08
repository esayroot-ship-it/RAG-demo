package com.example.rag.rag.chunk;

import lombok.Builder;
import lombok.Data;

/**
 * 切片结果模型，附带段落号与切片号。
 */
@Data
@Builder
public class ChunkFragment {

    private Integer paragraphNo;

    private Integer chunkNo;

    private String content;
}
