package com.chatroom.service.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * MCP 工具调用日志包装器
 * 
 * 该类实现了 ToolCallback 接口，用于包装原始的 MCP 工具回调对象。
 * 主要功能是在工具调用前后添加详细的日志记录，包括：
 * - 调用时间
 * - 会话ID
 * - 工具名称
 * - 调用参数
 * - 返回结果
 * - 执行耗时
 * - 错误信息（如果调用失败）
 * 
 * 通过这种方式，可以清晰地追踪每次 MCP 工具的调用情况。
 */
public class LoggingToolCallback implements ToolCallback {

    /** 日志记录器 */
    private static final Logger log = LoggerFactory.getLogger(LoggingToolCallback.class);
    
    /** 时间格式化器，用于格式化日志中的时间戳 */
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    /** 被包装的原始工具回调对象 */
    private final ToolCallback delegate;
    
    /** 当前会话ID，用于关联日志 */
    private final String sessionId;

    /**
     * 构造函数
     * 
     * @param delegate 原始的工具回调对象
     * @param sessionId 当前会话ID
     */
    public LoggingToolCallback(ToolCallback delegate, String sessionId) {
        this.delegate = delegate;
        this.sessionId = sessionId;
    }

    /**
     * 执行工具调用
     * 
     * 该方法会：
     * 1. 记录调用开始日志（包含时间、会话ID、工具名称、参数）
     * 2. 调用原始工具的 call 方法
     * 3. 记录调用完成日志（包含时间、会话ID、工具名称、耗时、结果）
     * 4. 如果调用失败，记录错误日志
     * 
     * @param functionInput 工具调用的输入参数（JSON 格式字符串）
     * @return 工具调用的返回结果
     * @throws RuntimeException 如果工具调用失败
     */
    @Override
    public String call(String functionInput) {
        // 记录当前调用时间
        String callTime = LocalDateTime.now().format(TIME_FORMATTER);
        // 获取工具定义的名称
        String toolName = getToolDefinition().name();
        
        // 打印工具调用开始日志
        log.info("┌──────────────────────────────────────────────────────────────────┐");
        log.info("│                      MCP 工具调用                                │");
        log.info("├──────────────────────────────────────────────────────────────────┤");
        log.info("│ 调用时间: {}", callTime);
        log.info("│ 会话ID:   {}", sessionId);
        log.info("│ 工具名称: {}", toolName);
        log.info("│ 调用参数: {}", functionInput.length() > 500 ? functionInput.substring(0, 500) + "..." : functionInput);
        log.info("└──────────────────────────────────────────────────────────────────┘");
        
        // 记录开始时间，用于计算耗时
        long startTime = System.currentTimeMillis();
        
        try {
            // 执行实际的工具调用
            String result = delegate.call(functionInput);
            
            // 计算执行耗时
            long duration = System.currentTimeMillis() - startTime;
            // 记录完成时间
            String responseTime = LocalDateTime.now().format(TIME_FORMATTER);
            
            // 打印工具调用完成日志
            log.info("┌──────────────────────────────────────────────────────────────────┐");
            log.info("│                    MCP 工具调用完成                              │");
            log.info("├──────────────────────────────────────────────────────────────────┤");
            log.info("│ 完成时间: {}", responseTime);
            log.info("│ 会话ID:   {}", sessionId);
            log.info("│ 工具名称: {}", toolName);
            log.info("│ 耗时:     {} ms", duration);
            log.info("│ 返回结果: {}", result != null && result.length() > 500 ? result.substring(0, 500) + "..." : result);
            log.info("└──────────────────────────────────────────────────────────────────┘");
            
            return result;
        } catch (Exception e) {
            // 计算执行耗时（即使失败也要记录）
            long duration = System.currentTimeMillis() - startTime;
            // 记录错误时间
            String errorTime = LocalDateTime.now().format(TIME_FORMATTER);
            
            // 打印工具调用失败日志
            log.error("┌──────────────────────────────────────────────────────────────────┐");
            log.error("│                    MCP 工具调用失败                              │");
            log.error("├──────────────────────────────────────────────────────────────────┤");
            log.error("│ 失败时间: {}", errorTime);
            log.error("│ 会话ID:   {}", sessionId);
            log.error("│ 工具名称: {}", toolName);
            log.error("│ 耗时:     {} ms", duration);
            log.error("│ 错误信息: {}", e.getMessage());
            log.error("└──────────────────────────────────────────────────────────────────┘");
            
            // 抛出异常，让上层处理
            throw e;
        }
    }

    /**
     * 获取工具定义
     * 
     * @return 工具的定义信息，包括名称、描述、参数模式等
     */
    @Override
    public ToolDefinition getToolDefinition() {
        return delegate.getToolDefinition();
    }
}
