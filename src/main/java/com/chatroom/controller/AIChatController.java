package com.chatroom.controller;

import com.chatroom.common.enums.AIProviderType;
import com.chatroom.service.ai.AIProviderFactory;
import com.chatroom.service.ai.AIProviderService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * AI 聊天控制器
 * 
 * 该控制器提供 AI 对话相关的 REST API 接口。
 * 主要功能：
 * - 流式对话（SSE）
 * - 多提供者支持（Spring AI、LangChain4j）
 * - 会话历史管理
 * 
 * API 端点：
 * - POST /api/ai/chat: 使用默认提供者进行对话
 * - POST /api/ai/chat/{provider}: 使用指定提供者进行对话
 * - GET /api/ai/providers: 获取所有可用的提供者列表
 * - DELETE /api/ai/history/{conversationId}: 清除会话历史
 */
@RestController
@RequestMapping("/api/ai")
public class AIChatController {

    /** AI 提供者工厂 */
    private final AIProviderFactory providerFactory;
    
    /** 线程池，用于异步处理 SSE 响应 */
    private final ExecutorService executor = Executors.newCachedThreadPool();

    /**
     * 构造函数
     * 
     * @param providerFactory AI 提供者工厂（自动注入）
     */
    public AIChatController(AIProviderFactory providerFactory) {
        this.providerFactory = providerFactory;
    }

    /**
     * 使用默认提供者进行对话
     * 
     * @param request 对话请求
     * @return SSE 发射器
     */
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chat(@RequestBody ChatRequest request) {
        return chatWithProvider(request, null);
    }

    /**
     * 使用指定提供者进行对话
     * 
     * @param request 对话请求
     * @param provider 提供者代码（可选）
     * @return SSE 发射器
     */
    @PostMapping(value = "/chat/{provider}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatWithProvider(
            @RequestBody ChatRequest request,
            @PathVariable(required = false) String provider) {
        
        // 创建 SSE 发射器，超时时间 60 秒
        SseEmitter emitter = new SseEmitter(60000L);
        
        // 获取 AI 提供者
        AIProviderService aiProvider = provider != null 
                ? providerFactory.getProvider(provider) 
                : providerFactory.getProvider();

        // 异步处理对话请求
        executor.execute(() -> {
            try {
                // 获取流式响应
                Flux<String> responseFlux = aiProvider.chat(
                        request.getMessage(), 
                        request.getConversationId()
                );
                
                // 订阅响应流
                responseFlux.subscribe(
                        chunk -> {
                            try {
                                // 发送 SSE 事件
                                emitter.send(SseEmitter.event()
                                        .data(chunk)
                                        .name("message"));
                            } catch (Exception e) {
                                emitter.completeWithError(e);
                            }
                        },
                        error -> emitter.completeWithError(error),
                        () -> emitter.complete()
                );
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });

        // 设置超时和错误处理
        emitter.onTimeout(emitter::complete);
        emitter.onError(e -> emitter.complete());

        return emitter;
    }

    /**
     * 获取所有可用的提供者列表
     * 
     * @return 提供者列表和默认提供者信息
     */
    @GetMapping("/providers")
    public ResponseEntity<Map<String, Object>> getProviders() {
        Map<String, Object> result = new HashMap<>();
        
        // 构建提供者列表
        List<Map<String, String>> providers = List.of(AIProviderType.values()).stream()
                .map(type -> {
                    Map<String, String> providerInfo = new HashMap<>();
                    providerInfo.put("code", type.getCode());
                    providerInfo.put("displayName", type.getDisplayName());
                    return providerInfo;
                })
                .collect(Collectors.toList());
        
        result.put("providers", providers);
        result.put("default", providerFactory.getDefaultProviderType().getCode());
        
        return ResponseEntity.ok(result);
    }

    /**
     * 清除会话历史
     * 
     * @param conversationId 会话ID
     * @param provider 提供者代码（可选）
     * @return 操作结果
     */
    @DeleteMapping("/history/{conversationId}")
    public ResponseEntity<Map<String, String>> clearHistory(
            @PathVariable String conversationId,
            @RequestParam(required = false) String provider) {
        
        // 获取 AI 提供者
        AIProviderService aiProvider = provider != null 
                ? providerFactory.getProvider(provider) 
                : providerFactory.getProvider();
        
        // 清除会话历史
        aiProvider.clearHistory(conversationId);
        
        // 构建响应
        Map<String, String> result = new HashMap<>();
        result.put("message", "会话历史已清除");
        result.put("conversationId", conversationId);
        result.put("provider", aiProvider.getProviderName());
        
        return ResponseEntity.ok(result);
    }

    /**
     * 对话请求 DTO
     */
    public static class ChatRequest {
        private String message;
        private String conversationId;

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getConversationId() {
            return conversationId;
        }

        public void setConversationId(String conversationId) {
            this.conversationId = conversationId;
        }
    }
}
