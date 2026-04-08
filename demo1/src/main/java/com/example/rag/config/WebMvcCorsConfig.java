package com.example.rag.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 全局跨域配置。
 * 这里统一放开 REST 和 SSE 接口的跨域访问，便于前后端分离联调。
 */
@Configuration
public class WebMvcCorsConfig implements WebMvcConfigurer {

    private final RagProperties ragProperties;

    public WebMvcCorsConfig(RagProperties ragProperties) {
        this.ragProperties = ragProperties;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(ragProperties.getCors().getAllowedOrigins().toArray(String[]::new))
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Content-Type", "Cache-Control")
                .allowCredentials(Boolean.TRUE.equals(ragProperties.getCors().getAllowCredentials()))
                .maxAge(ragProperties.getCors().getMaxAge());
    }
}
