package com.chatroom.config.ai;

import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 智谱 AI 配置类
 *
 * 该配置类用于配置 Spring AI 框架使用的智谱 GLM 模型。
 * 主要功能：
 * - 配置 OpenAI 兼容的 API 客户端（智谱 API 兼容 OpenAI 接口）
 * - 配置聊天模型参数（模型名称、温度等）
 *
 * 配置项：
 * - spring.ai.openai.api-key: 智谱 API 密钥
 * - spring.ai.openai.base-url: 智谱 API 基础 URL
 * - spring.ai.openai.chat.options.model: 模型名称（默认 glm-4-flash）
 * - spring.ai.openai.chat.options.temperature: 温度参数（默认 0.7）
 */
@Configuration
public class ZhipuAIConfig {

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    @Value("${spring.ai.openai.base-url}")
    private String baseUrl;

    @Value("${spring.ai.openai.chat.options.model}")
    private String model;

    @Value("${spring.ai.openai.chat.options.temperature:0.7}")
    private Double temperature;

    @Value("${spring.ai.openai.embedding.options.model:embedding-2}")
    private String embeddingModel;

    /**
     * 创建 OpenAI API 客户端
     *
     * 智谱 API 兼容 OpenAI 接口，因此使用 OpenAiApi 客户端。
     *
     * @return OpenAiApi 实例
     */
    @Bean
    public OpenAiApi openAiApi() {
        return OpenAiApi.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .completionsPath("/chat/completions")
                .embeddingsPath("/v4/embeddings")
                .build();
    }

    /**
     * 创建聊天模型
     *
     * @param openAiApi OpenAI API 客户端
     * @return OpenAiChatModel 实例
     */
    @Bean
    public OpenAiChatModel openAiChatModel(OpenAiApi openAiApi) {
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(model)
                .temperature(temperature)
                .build();

        return OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(options)
                .build();
    }

    @Bean
     public OpenAiEmbeddingModel openAiEmbeddingModel(OpenAiApi openAiApi) {
         return new OpenAiEmbeddingModel(openAiApi);
     }
}
