package com.chatroom.service.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Spring AI 提供者服务
 * 
 * 该类实现了 AIProviderService 接口，使用 Spring AI 框架提供 AI 对话功能。
 * 主要特性：
 * - 集成智谱 GLM-4-Flash 模型
 * - 支持 MCP (Model Context Protocol) 工具调用
 * - 支持会话历史管理
 * - 提供流式响应（SSE）
 * - 详细的日志记录
 * 
 * @see AIProviderService
 * @see LoggingToolCallback
 */
@Service
public class SpringAiProviderService implements AIProviderService {

    /** 日志记录器 */
    private static final Logger log = LoggerFactory.getLogger(SpringAiProviderService.class);
    
    /** 时间格式化器，用于日志输出 */
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    /** 聊天模型，用于与 AI 进行对话 */
    private final ChatModel chatModel;

    /** 知识库服务 */
    @Autowired
    private KnowledgeBaseService knowledgeBaseService;

    /** 原始的 MCP 工具回调列表 */
    private final List<ToolCallback> originalToolCallbacks;
    
    /** 会话历史记录，key 为会话ID，value 为消息列表 */
    private final Map<String, List<Message>> conversationHistory = new ConcurrentHashMap<>();

    /**
     * 系统提示词
     * 
     * 定义 AI 助手的角色和行为规范，包括：
     * - 身份定位：智能客服助手
     * - 可用工具：文件系统工具、天气工具
     * - 回复风格：友好、专业、简洁
     */
    private static final String SYSTEM_PROMPT = """
        你是一个智能客服助手，专门为聊天室用户提供帮助。
        请用友好、专业的语气回答用户的问题。回答要简洁明了，避免过长的回复。
        
        你可以使用以下 MCP 工具：
        
        1. 文件系统工具：
           - 读取、写入、列出文件
           - 创建目录、搜索文件
        
        2. 数据库工具（已自动连接到 chatroom 数据库，无需调用 connect_mysql）：
           - execute_query: 执行 SQL 查询（SELECT 语句）
           - show_tables: 显示所有表
           - describe_table: 查看表结构
           - show_databases: 显示所有数据库
           - 数据库表包括：user（用户）、chatroom（聊天室）、message（消息）、chatroom_member（聊天室成员）
           - 注意：数据库已经连接好了，直接使用 execute_query 等工具即可，不要调用 connect_mysql
        
        3. 天气工具：
           - 查询指定城市的天气预报
           - 获取当前天气状况
        
        当用户询问文件相关问题时，请使用文件系统工具。
        当用户询问数据库相关问题时（如用户信息、聊天室信息），请直接使用 execute_query 工具执行 SQL 查询。
        当用户询问天气相关问题时，请使用天气工具（注意：城市名需要使用英文，如 Beijing 而不是 北京）。
        """;

    /**
     * 构造函数 - 通过依赖注入初始化服务
     * 
     * @param chatModel Spring AI 的聊天模型，由 Spring 容器自动注入
     * @param toolCallbackProvider MCP 工具回调提供者，由 Spring 容器自动注入（可选）
     */
    public SpringAiProviderService(ChatModel chatModel, 
                                    @org.springframework.beans.factory.annotation.Autowired(required = false) 
                                    SyncMcpToolCallbackProvider toolCallbackProvider) {
        this.chatModel = chatModel;
        
        this.originalToolCallbacks = new ArrayList<>();
        
        if (toolCallbackProvider != null) {
            ToolCallback[] callbacks = toolCallbackProvider.getToolCallbacks();
            this.originalToolCallbacks.addAll(Arrays.asList(callbacks));
        }
        
        log.info("Spring AI Provider 初始化完成");
        if (!this.originalToolCallbacks.isEmpty()) {
            log.info("已加载 {} 个工具:", this.originalToolCallbacks.size());
            this.originalToolCallbacks.forEach(tool -> 
                log.info("  - {}", tool.getToolDefinition().name())
            );
        } else {
            log.info("未加载任何工具");
        }
    }

    /**
     * 获取提供者名称
     * 
     * @return 提供者的显示名称
     */
    @Override
    public String getProviderName() {
        return "Spring AI (智谱GLM-4-Flash + MCP工具)";
    }

    /**
     * 获取当前时间字符串
     * 
     * @return 格式化后的当前时间
     */
    private String currentTime() {
        return LocalDateTime.now().format(TIME_FORMATTER);
    }

    /**
     * 包装工具回调，添加日志记录功能
     * 
     * 该方法将原始的工具回调包装为 LoggingToolCallback，
     * 以便在工具调用时记录详细的日志信息。
     * 
     * @param sessionId 当前会话ID
     * @return 包装后的工具回调列表
     */
    private List<ToolCallback> wrapToolCallbacks(String sessionId) {
        return originalToolCallbacks.stream()
                .map(tool -> new LoggingToolCallback(tool, sessionId))
                .collect(Collectors.toList());
    }

    /**
     * 执行对话 - 核心方法
     * 
     * 该方法实现了流式对话功能，主要流程：
     * 1. 记录请求日志（时间、会话ID、用户消息）
     * 2. 获取或创建会话历史
     * 3. 构建 ChatClient，配置 MCP 工具
     * 4. 发送消息并获取流式响应
     * 5. 处理响应流，记录完成日志
     * 6. 更新会话历史
     * 
     * @param userMessage 用户输入的消息
     * @param conversationId 会话ID（可选，用于保持对话上下文）
     * @return 流式响应（Flux<String>）
     */
    @Override
    public Flux<String> chat(String userMessage, String conversationId) {
        String sessionId = conversationId != null ? conversationId : "default";
        String requestTime = currentTime();

        String knowledgeContext = "";
        try {
            if (knowledgeBaseService != null) {
                knowledgeContext = knowledgeBaseService.buildContext(userMessage, 3);
            }
        } catch (Exception e) {
            log.warn("知识库查询失败: {}", e.getMessage());
        }

        log.info("╔══════════════════════════════════════════════════════════════════╗");
        log.info("║                    Spring AI 对话请求                            ║");
        log.info("╠══════════════════════════════════════════════════════════════════╣");
        log.info("║ 请求时间: {}", requestTime);
        log.info("║ 会话ID:   {}", sessionId);
        log.info("║ 用户消息: {}", userMessage);
        log.info("║ 知识库匹配: {}", knowledgeContext.isEmpty() ? "无" : "有");
        log.info("║ 可用工具: {} 个", originalToolCallbacks.size());
        log.info("╚══════════════════════════════════════════════════════════════════╝");

        List<Message> messages = conversationHistory.computeIfAbsent(sessionId, k -> {
            List<Message> list = new ArrayList<>();
            list.add(new SystemMessage(SYSTEM_PROMPT));
            return list;
        });

        String fullUserMessage = userMessage;
        if (!knowledgeContext.isEmpty()) {
            fullUserMessage = userMessage + "\n\n" + knowledgeContext;
        }
        messages.add(new UserMessage(fullUserMessage));

        ChatClient.Builder builder = ChatClient.builder(chatModel);

        if (!originalToolCallbacks.isEmpty()) {
            List<ToolCallback> wrappedToolCallbacks = wrapToolCallbacks(sessionId);
            builder.defaultToolCallbacks(wrappedToolCallbacks.toArray(new ToolCallback[0]));
        }

        ChatClient chatClient = builder.build();

        StringBuilder fullResponse = new StringBuilder();

        // 发送请求并处理流式响应
        return chatClient.prompt()
                .messages(messages)
                .stream()
                .content()
                // 处理每个响应片段
                .doOnNext(chunk -> {
                    if (chunk != null && !chunk.isEmpty()) {
                        fullResponse.append(chunk);
                        log.debug("[{}] 收到内容: {}", currentTime(), chunk);
                    }
                })
                // 响应完成时的处理
                .doOnComplete(() -> {
                    String response = fullResponse.toString();
                    String responseTime = currentTime();
                    
                    // 打印响应日志
                    log.info("╔══════════════════════════════════════════════════════════════════╗");
                    log.info("║                    Spring AI 对话响应                            ║");
                    log.info("╠══════════════════════════════════════════════════════════════════╣");
                    log.info("║ 响应时间: {}", responseTime);
                    log.info("║ 会话ID:   {}", sessionId);
                    log.info("║ 响应内容: {}", response.length() > 200 ? response.substring(0, 200) + "..." : response);
                    log.info("╚══════════════════════════════════════════════════════════════════╝");
                    
                    // 将 AI 响应添加到历史记录
                    if (!response.isEmpty()) {
                        messages.add(new AssistantMessage(response));
                    }
                    
                    // 如果历史消息过多，进行裁剪以控制内存使用
                    if (messages.size() > 20) {
                        List<Message> trimmed = new ArrayList<>();
                        // 保留系统提示词
                        trimmed.add(messages.get(0));
                        // 保留最近 10 条消息
                        trimmed.addAll(messages.subList(messages.size() - 10, messages.size()));
                        conversationHistory.put(sessionId, trimmed);
                    }
                })
                // 错误处理
                .doOnError(error -> {
                    String errorTime = currentTime();
                    
                    // 打印错误日志
                    log.error("╔══════════════════════════════════════════════════════════════════╗");
                    log.error("║                    Spring AI 对话错误                            ║");
                    log.error("╠══════════════════════════════════════════════════════════════════╣");
                    log.error("║ 错误时间: {}", errorTime);
                    log.error("║ 会话ID:   {}", sessionId);
                    log.error("║ 错误信息: {}", error.getMessage());
                    log.error("╚══════════════════════════════════════════════════════════════════╝");
                    
                    // 发生错误时，移除最后添加的用户消息
                    if (!messages.isEmpty()) {
                        messages.remove(messages.size() - 1);
                    }
                });
    }

    /**
     * 清除指定会话的历史记录
     * 
     * @param conversationId 要清除的会话ID
     */
    @Override
    public void clearHistory(String conversationId) {
        if (conversationId != null) {
            conversationHistory.remove(conversationId);
            log.info("[{}] 已清除会话历史: {}", currentTime(), conversationId);
        }
    }
}
