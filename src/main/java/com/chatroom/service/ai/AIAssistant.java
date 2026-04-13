package com.chatroom.service.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;

/**
 * AI 助手接口
 * 
 * 该接口定义了 LangChain4j 框架的 AI 助手规范。
 * LangChain4j 框架会自动实现该接口，提供：
 * - 与大语言模型的交互
 * - 会话记忆管理（通过 @MemoryId）
 * - 系统提示词配置（通过 @SystemMessage）
 * - 流式响应支持（通过 TokenStream）
 * - MCP 工具调用能力
 * 
 * 使用方式：
 * <pre>
 * // 注入 AI 助手
 * @Autowired
 * private AIAssistant aiAssistant;
 * 
 * // 调用对话方法
 * TokenStream stream = aiAssistant.chat("session-001", "你好");
 * </pre>
 * 
 * @see LangChain4jProviderService
 */
public interface AIAssistant {

    /**
     * 执行对话
     * 
     * 该方法使用 @SystemMessage 注解定义系统提示词，
     * 配置 AI 助手的行为规范和可用工具。
     * 
     * 系统提示词包含：
     * - 身份定位：智能客服助手
     * - 回复风格：友好、专业、简洁
     * - 可用工具：
     *   1. 文件系统工具：读取、写入、列出文件，创建目录、搜索文件
     *   2. 数据库工具：查询表结构、执行 SQL、查询用户和聊天室数据
     *   3. 天气工具：查询天气预报、当前天气、未来天气
     * 
     * @param conversationId 会话ID，用于保持对话上下文（通过 @MemoryId 注解）
     * @param userMessage 用户输入的消息（通过 @UserMessage 注解）
     * @return TokenStream 流式响应，支持异步处理每个生成的 token
     */
    @SystemMessage("""
        你是一个智能客服助手，专门为聊天室用户提供帮助。
        请用友好、专业的语气回答用户的问题。回答要简洁明了，避免过长的回复。
        
        你可以使用以下 MCP 工具：
        
        1. 文件系统工具：
           - 读取、写入、列出文件
           - 创建目录、搜索文件
        
        2. 数据库工具：
           - 查询数据库表结构
           - 执行 SQL 查询语句
           - 查询用户信息、聊天室数据等
        
        3. 天气工具：
           - 查询指定城市的天气预报
           - 获取当前天气状况
           - 查询未来几天的天气预报
        
        当用户询问数据库相关问题时，请使用数据库工具进行查询。
        当用户询问天气相关问题时，请使用天气工具进行查询。
        例如：查询用户列表、聊天室信息、天气情况等。
        """)
    TokenStream chat(@MemoryId String conversationId, @dev.langchain4j.service.UserMessage String userMessage);
}
