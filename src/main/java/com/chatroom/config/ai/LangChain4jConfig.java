package com.chatroom.config.ai;

import com.chatroom.service.ai.AIAssistant;
import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.community.model.zhipu.ZhipuAiStreamingChatModel;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;

/**
 * LangChain4j 配置类
 * 
 * 该配置类用于配置 LangChain4j 框架，集成智谱 GLM 模型和 MCP 工具。
 * 主要功能：
 * - 配置智谱 GLM 聊天模型（同步和流式）
 * - 配置 MCP 客户端（文件系统、数据库、天气）
 * - 创建 AI 助手服务
 * 
 * MCP 工具集成：
 * 1. 文件系统工具：读取、写入、列出文件，创建目录、搜索文件
 * 2. 数据库工具：查询表结构、执行 SQL、查询用户和聊天室数据
 * 3. 天气工具：查询天气预报、当前天气、未来天气
 */
@Configuration
public class LangChain4jConfig {

    private static final Logger log = LoggerFactory.getLogger(LangChain4jConfig.class);

    @Value("${zhipu.api-key}")
    private String apiKey;

    @Value("${zhipu.model:glm-4-flash}")
    private String model;

    @Value("${mcp.filesystem.enabled:true}")
    private boolean filesystemEnabled;

    @Value("${mcp.filesystem.command:npx.cmd}")
    private String filesystemCommand;

    @Value("${mcp.filesystem.package:@modelcontextprotocol/server-filesystem}")
    private String filesystemPackage;

    @Value("${mcp.filesystem.path}")
    private String filesystemPath;

    @Value("${mcp.database.enabled:true}")
    private boolean databaseEnabled;

    @Value("${mcp.database.command:npx.cmd}")
    private String databaseCommand;

    @Value("${mcp.database.package:@benborla29/mcp-server-mysql}")
    private String databasePackage;

    @Value("${mcp.database.host:127.0.0.1}")
    private String databaseHost;

    @Value("${mcp.database.port:3306}")
    private String databasePort;

    @Value("${mcp.database.user:root}")
    private String databaseUser;

    @Value("${mcp.database.password:root}")
    private String databasePassword;

    @Value("${mcp.database.database:chatroom}")
    private String databaseName;

    @Value("${mcp.weather.enabled:true}")
    private boolean weatherEnabled;

    @Value("${mcp.weather.command:npx.cmd}")
    private String weatherCommand;

    @Value("${mcp.weather.package:@rehmatalisayany/weather-mcp-server}")
    private String weatherPackage;

    /**
     * 创建智谱同步聊天模型
     * 
     * @return ZhipuAiChatModel 实例
     */
    @Bean
    public ZhipuAiChatModel zhipuAiChatModel() {
        return ZhipuAiChatModel.builder()
                .apiKey(apiKey)
                .model(model)
                .callTimeout(Duration.ofSeconds(60))
                .connectTimeout(Duration.ofSeconds(60))
                .writeTimeout(Duration.ofSeconds(60))
                .readTimeout(Duration.ofSeconds(60))
                .build();
    }

    /**
     * 创建智谱流式聊天模型
     * 
     * @return ZhipuAiStreamingChatModel 实例
     */
    @Bean
    public ZhipuAiStreamingChatModel zhipuAiStreamingChatModel() {
        return ZhipuAiStreamingChatModel.builder()
                .apiKey(apiKey)
                .model(model)
                .callTimeout(Duration.ofSeconds(60))
                .connectTimeout(Duration.ofSeconds(60))
                .writeTimeout(Duration.ofSeconds(60))
                .readTimeout(Duration.ofSeconds(60))
                .build();
    }

    /**
     * 创建文件系统 MCP 客户端
     * 
     * @return McpClient 实例
     */
    @Bean
    public McpClient filesystemMcpClient() {
        log.info("初始化文件系统 MCP 客户端...");
        log.info("MCP 命令: {} -y {} {}", filesystemCommand, filesystemPackage, filesystemPath);
        
        StdioMcpTransport transport = new StdioMcpTransport.Builder()
                .command(List.of(
                        filesystemCommand,
                        "-y",
                        filesystemPackage,
                        filesystemPath
                ))
                .logEvents(true)
                .build();

        return new DefaultMcpClient.Builder()
                .transport(transport)
                .toolExecutionTimeout(Duration.ofSeconds(60))
                .build();
    }

    /**
     * 创建数据库 MCP 客户端
     * 
     * @return McpClient 实例
     */
    @Bean
    public McpClient databaseMcpClient() {
        log.info("初始化数据库 MCP 客户端...");
        log.info("MCP 命令: {} -y {} --mysqlHost={} --mysqlPort={} --mysqlUser={} --mysqlDatabase={}", 
                databaseCommand, databasePackage, databaseHost, databasePort, databaseUser, databaseName);
        
        StdioMcpTransport transport = new StdioMcpTransport.Builder()
                .command(List.of(
                        databaseCommand,
                        "-y",
                        databasePackage,
                        "--mysqlHost=" + databaseHost,
                        "--mysqlPort=" + databasePort,
                        "--mysqlUser=" + databaseUser,
                        "--mysqlPassword=" + databasePassword,
                        "--mysqlDatabase=" + databaseName
                ))
                .logEvents(true)
                .build();

        return new DefaultMcpClient.Builder()
                .transport(transport)
                .toolExecutionTimeout(Duration.ofSeconds(60))
                .build();
    }

    /**
     * 创建天气 MCP 客户端
     * 
     * @return McpClient 实例
     */
    @Bean
    public McpClient weatherMcpClient() {
        log.info("初始化天气 MCP 客户端...");
        log.info("MCP 命令: {} {}", weatherCommand, weatherPackage);
        
        StdioMcpTransport transport = new StdioMcpTransport.Builder()
                .command(List.of(
                        weatherCommand,
                        weatherPackage
                ))
                .logEvents(true)
                .build();

        return new DefaultMcpClient.Builder()
                .transport(transport)
                .toolExecutionTimeout(Duration.ofSeconds(60))
                .build();
    }

    /**
     * 创建 MCP 工具提供者
     * 
     * 整合文件系统、数据库和天气三个 MCP 客户端的工具。
     * 
     * @param filesystemMcpClient 文件系统 MCP 客户端
     * @param databaseMcpClient 数据库 MCP 客户端
     * @param weatherMcpClient 天气 MCP 客户端
     * @return ToolProvider 实例
     */
    @Bean
    public ToolProvider mcpToolProvider(McpClient filesystemMcpClient, McpClient databaseMcpClient, McpClient weatherMcpClient) {
        log.info("创建 MCP Tool Provider，集成文件系统、数据库和天气工具...");
        return dev.langchain4j.mcp.McpToolProvider.builder()
                .mcpClients(List.of(filesystemMcpClient, databaseMcpClient, weatherMcpClient))
                .build();
    }

    /**
     * 创建 AI 助手
     * 
     * 使用 LangChain4j 的 AiServices 构建器创建 AI 助手实例。
     * 
     * @param streamingChatModel 流式聊天模型
     * @param toolProvider MCP 工具提供者
     * @return AIAssistant 实例
     */
    @Bean
    public AIAssistant aiAssistant(ZhipuAiStreamingChatModel streamingChatModel, ToolProvider toolProvider) {
        log.info("创建 AI Assistant，集成 MCP 工具...");
        return AiServices.builder(AIAssistant.class)
                .streamingChatLanguageModel(streamingChatModel)
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(20))
                .toolProvider(toolProvider)
                .build();
    }
}
