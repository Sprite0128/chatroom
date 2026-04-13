package com.chatroom.service.ai;

import dev.langchain4j.service.TokenStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

/**
 * LangChain4j 提供者服务
 * 
 * 该类实现了 AIProviderService 接口，使用 LangChain4j 框架提供 AI 对话功能。
 * 主要特性：
 * - 集成智谱 GLM-4-Flash 模型
 * - 支持 MCP (Model Context Protocol) 工具调用
 * - 支持会话历史管理（通过 ChatMemory）
 * - 提供流式响应（基于 TokenStream）
 * 
 * @see AIProviderService
 * @see AIAssistant
 */
@Service
public class LangChain4jProviderService implements AIProviderService {

    /** 日志记录器 */
    private static final Logger log = LoggerFactory.getLogger(LangChain4jProviderService.class);

    /** AI 助手接口，由 LangChain4j 框架自动实现 */
    private final AIAssistant aiAssistant;

    /**
     * 构造函数 - 通过依赖注入初始化服务
     * 
     * @param aiAssistant LangChain4j 的 AI 助手接口（自动注入）
     */
    public LangChain4jProviderService(AIAssistant aiAssistant) {
        this.aiAssistant = aiAssistant;
        log.info("LangChain4j Provider 初始化完成");
    }

    /**
     * 获取提供者名称
     * 
     * @return 提供者的显示名称
     */
    @Override
    public String getProviderName() {
        return "LangChain4j (智谱GLM-4-Flash + MCP工具)";
    }

    /**
     * 执行对话 - 核心方法
     * 
     * 该方法实现了流式对话功能，主要流程：
     * 1. 确定会话ID
     * 2. 创建响应 Sink（用于发射响应流）
     * 3. 调用 AI 助手的 chat 方法获取 TokenStream
     * 4. 处理 TokenStream 的各种事件：
     *    - onPartialResponse: 每个新生成的 token
     *    - onCompleteResponse: 响应完成
     *    - onError: 发生错误
     * 5. 将 token 发射到 Flux 流中
     * 
     * @param userMessage 用户输入的消息
     * @param conversationId 会话ID（可选，用于保持对话上下文）
     * @return 流式响应（Flux<String>）
     */
    @Override
    public Flux<String> chat(String userMessage, String conversationId) {
        // 确定会话ID，如果未提供则使用默认值
        String sessionId = conversationId != null ? conversationId : "default";
        
        // 打印请求日志
        log.info("=== LangChain4j 对话开始 ===");
        log.info("会话ID: {}", sessionId);
        log.info("用户消息: {}", userMessage);
        
        // 创建 Sink，用于发射响应流
        // unicast() 表示只能有一个订阅者
        // onBackpressureBuffer() 表示使用缓冲区处理背压
        Sinks.Many<String> sink = Sinks.many().unicast().onBackpressureBuffer();
        
        // 用于累积完整响应
        StringBuilder fullResponse = new StringBuilder();

        // 调用 AI 助手，获取 TokenStream
        TokenStream tokenStream = aiAssistant.chat(sessionId, userMessage);

        // 设置 TokenStream 的事件处理器
        tokenStream
            // 处理每个新生成的 token
            .onPartialResponse(token -> {
                if (token != null && !token.isEmpty()) {
                    fullResponse.append(token);
                    log.debug("收到token: {}", token);
                    // 将 token 发射到流中
                    sink.tryEmitNext(token);
                }
            })
            // 响应完成时的处理
            .onCompleteResponse(response -> {
                String responseText = fullResponse.toString();
                log.info("LangChain4j 响应完成: {}", responseText);
                log.info("=== LangChain4j 对话结束 ===");
                // 完成流
                sink.tryEmitComplete();
            })
            // 错误处理
            .onError(error -> {
                log.error("LangChain4j 对话失败: {}", error.getMessage(), error);
                log.error("=== LangChain4j 对话异常结束 ===");
                // 将错误发射到流中
                sink.tryEmitError(error);
            })
            // 启动流处理
            .start();

        // 返回 Flux 流
        return sink.asFlux();
    }

    /**
     * 清除指定会话的历史记录
     * 
     * 注意：LangChain4j 的会话历史由 ChatMemory 自动管理，
     * 该方法仅打印日志，不做实际操作。
     * 
     * @param conversationId 要清除的会话ID
     */
    @Override
    public void clearHistory(String conversationId) {
        log.info("LangChain4j 会话历史由 ChatMemory 自动管理，会话ID: {}", conversationId);
    }
}
