package com.chatroom.service.ai;

import reactor.core.publisher.Flux;

/**
 * AI 提供者服务接口
 * 
 * 该接口定义了 AI 对话服务的标准规范，支持多种 AI 框架实现。
 * 主要功能：
 * - 提供流式对话能力（基于 Reactor Flux）
 * - 支持会话管理（通过 conversationId 保持上下文）
 * - 提供者信息查询
 * 
 * 实现类：
 * - SpringAiProviderService: 基于 Spring AI 框架的实现
 * - LangChain4jProviderService: 基于 LangChain4j 框架的实现
 * 
 * @see SpringAiProviderService
 * @see LangChain4jProviderService
 * @see AIProviderFactory
 */
public interface AIProviderService {
    
    /**
     * 获取提供者名称
     * 
     * @return 提供者的显示名称，用于前端展示
     */
    String getProviderName();
    
    /**
     * 执行对话
     * 
     * @param userMessage 用户输入的消息
     * @param conversationId 会话ID，用于保持对话上下文（可选）
     * @return 流式响应，每个元素是一个文本片段
     */
    Flux<String> chat(String userMessage, String conversationId);
    
    /**
     * 清除指定会话的历史记录
     * 
     * @param conversationId 要清除的会话ID
     */
    void clearHistory(String conversationId);
}
