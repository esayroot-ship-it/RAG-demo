package com.example.rag.config;

import com.example.rag.common.Constants;
import jakarta.validation.constraints.Min;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 原型项目所有自定义配置统一收口到 rag 前缀。
 */
@Data
@ConfigurationProperties(prefix = "rag")
public class RagProperties {

    private final Storage storage = new Storage();

    private final Chunk chunk = new Chunk();

    private final DeepSeek deepSeek = new DeepSeek();

    private final SiliconFlow siliconFlow = new SiliconFlow();

    private final Qdrant qdrant = new Qdrant();

    private final Retrieval retrieval = new Retrieval();

    private final Cors cors = new Cors();

    @Data
    public static class Storage {

        /**
         * 文档上传后的本地保存目录。
         */
        private String uploadDir = "data/uploads";
    }

    @Data
    public static class Chunk {

        /**
         * 单个切片的目标字符长度。
         */
        @Min(100)
        private Integer size = 800;

        /**
         * 相邻切片的重叠字符数。
         */
        @Min(0)
        private Integer overlap = 120;
    }

    @Data
    public static class DeepSeek {

        private String baseUrl = "https://api.deepseek.com";

        private String apiKey = "";

        private String model = Constants.DEFAULT_CHAT_MODEL;

        private Double temperature = 0.2D;

        private Integer maxTokens = 2048;
    }

    @Data
    public static class SiliconFlow {

        private String baseUrl = "https://api.siliconflow.cn";

        private String apiKey = "";

        private String model = Constants.DEFAULT_EMBEDDING_MODEL;

        @Min(1)
        private Integer batchSize = 64;

        /**
         * 向量维度需要与 Qdrant 集合配置保持一致。
         */
        private Integer dimensions = 1024;
    }

    @Data
    public static class Qdrant {

        private String baseUrl = "http://localhost:6333";

        private String apiKey = "";

        private String collection = Constants.DEFAULT_QDRANT_COLLECTION;

        private Integer vectorSize = 1024;

        private String distance = "Cosine";

        private Boolean initializeCollection = true;
    }

    @Data
    public static class Retrieval {

        private Integer topK = 5;
    }

    @Data
    public static class Cors {

        /**
         * 允许跨域访问的来源列表。
         */
        private java.util.List<String> allowedOrigins = java.util.List.of(
                "http://localhost:3000",
                "http://127.0.0.1:3000",
                "http://localhost:5173",
                "http://127.0.0.1:5173"
        );

        /**
         * 是否允许携带 Cookie 等凭证。
         */
        private Boolean allowCredentials = true;

        /**
         * 预检请求缓存时间，单位秒。
         */
        private Long maxAge = 3600L;
    }
}
