package com.chatroom.common.enums;

/**
 * AI 提供者类型枚举
 * 
 * 该枚举定义了系统支持的 AI 服务提供者类型。
 * 每种类型包含：
 * - code: 唯一标识代码，用于配置文件和 API 调用
 * - displayName: 显示名称，用于前端展示
 * 
 * 支持的类型：
 * - SPRING_AI: Spring AI 框架实现
 * - LANGCHAIN4J: LangChain4j 框架实现（带 MCP 工具支持）
 * 
 * @see com.chatroom.service.ai.AIProviderFactory
 */
public enum AIProviderType {
    
    /** Spring AI 提供者 */
    SPRING_AI("spring-ai", "Spring AI"),
    
    /** LangChain4j 提供者（带 MCP 工具支持） */
    LANGCHAIN4J("langchain4j", "LangChain4j + MCP");

    /** 提供者代码，用于配置和 API 调用 */
    private final String code;
    
    /** 提供者显示名称，用于前端展示 */
    private final String displayName;

    /**
     * 构造函数
     * 
     * @param code 提供者代码
     * @param displayName 提供者显示名称
     */
    AIProviderType(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    /**
     * 获取提供者代码
     * 
     * @return 提供者代码
     */
    public String getCode() {
        return code;
    }

    /**
     * 获取提供者显示名称
     * 
     * @return 提供者显示名称
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * 根据代码获取提供者类型
     * 
     * 该方法支持不区分大小写的代码匹配。
     * 如果代码为 null 或未找到匹配项，返回默认值 LANGCHAIN4J。
     * 
     * @param code 提供者代码
     * @return 对应的提供者类型，未找到时返回 LANGCHAIN4J
     */
    public static AIProviderType fromCode(String code) {
        // 如果代码为 null，返回默认值
        if (code == null) {
            return LANGCHAIN4J;
        }
        
        // 遍历所有类型，查找匹配项（不区分大小写）
        for (AIProviderType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        
        // 未找到匹配项，返回默认值
        return LANGCHAIN4J;
    }
}
