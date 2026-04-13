package com.chatroom.service.ai;

import com.chatroom.common.enums.AIProviderType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI 提供者工厂
 * 
 * 该类实现了工厂设计模式，用于管理和切换不同的 AI 服务提供者。
 * 主要功能：
 * - 管理所有可用的 AI 提供者（Spring AI、LangChain4j）
 * - 支持通过配置指定默认提供者
 * - 提供按类型或代码获取提供者的方法
 * 
 * 使用示例：
 * <pre>
 * // 获取默认提供者
 * AIProviderService provider = factory.getProvider();
 * 
 * // 获取指定类型的提供者
 * AIProviderService springAi = factory.getProvider(AIProviderType.SPRING_AI);
 * 
 * // 通过代码获取提供者
 * AIProviderService provider = factory.getProvider("springai");
 * </pre>
 * 
 * @see AIProviderService
 * @see AIProviderType
 */
@Service
public class AIProviderFactory {

    /** 日志记录器 */
    private static final Logger log = LoggerFactory.getLogger(AIProviderFactory.class);

    /** 提供者映射表，key 为提供者类型，value 为服务实例 */
    private final Map<AIProviderType, AIProviderService> providers = new ConcurrentHashMap<>();
    
    /** 默认提供者类型 */
    private final AIProviderType defaultProvider;

    /**
     * 构造函数 - 通过依赖注入初始化所有提供者
     * 
     * @param springAiProviderService Spring AI 提供者（自动注入）
     * @param langChain4jProviderService LangChain4j 提供者（自动注入）
     * @param defaultProviderCode 默认提供者代码，从配置文件读取
     */
    public AIProviderFactory(
            SpringAiProviderService springAiProviderService,
            LangChain4jProviderService langChain4jProviderService,
            @Value("${ai.provider.default:langchain4j}") String defaultProviderCode) {
        
        // 注册所有提供者
        providers.put(AIProviderType.SPRING_AI, springAiProviderService);
        providers.put(AIProviderType.LANGCHAIN4J, langChain4jProviderService);
        
        // 设置默认提供者
        this.defaultProvider = AIProviderType.fromCode(defaultProviderCode);
        
        // 打印初始化日志
        log.info("=== AI Provider Factory 初始化 ===");
        log.info("可用提供者:");
        providers.forEach((type, service) -> 
            log.info("  - {}: {}", type.getCode(), service.getProviderName())
        );
        log.info("默认提供者: {}", defaultProvider.getDisplayName());
        log.info("=================================");
    }

    /**
     * 获取默认提供者
     * 
     * @return 默认的 AI 服务提供者
     */
    public AIProviderService getProvider() {
        return getProvider(defaultProvider);
    }

    /**
     * 根据类型获取提供者
     * 
     * @param type 提供者类型
     * @return 对应的 AI 服务提供者，如果未找到则返回默认提供者
     */
    public AIProviderService getProvider(AIProviderType type) {
        AIProviderService provider = providers.get(type);
        if (provider == null) {
            log.warn("未找到提供者: {}, 使用默认提供者: {}", type, defaultProvider);
            return providers.get(defaultProvider);
        }
        return provider;
    }

    /**
     * 根据代码获取提供者
     * 
     * @param code 提供者代码（如 "springai"、"langchain4j"）
     * @return 对应的 AI 服务提供者
     */
    public AIProviderService getProvider(String code) {
        AIProviderType type = AIProviderType.fromCode(code);
        return getProvider(type);
    }

    /**
     * 获取默认提供者类型
     * 
     * @return 默认提供者的类型枚举
     */
    public AIProviderType getDefaultProviderType() {
        return defaultProvider;
    }

    /**
     * 获取所有可用的提供者
     * 
     * @return 提供者映射表的副本
     */
    public Map<AIProviderType, AIProviderService> getAllProviders() {
        return new ConcurrentHashMap<>(providers);
    }
}
