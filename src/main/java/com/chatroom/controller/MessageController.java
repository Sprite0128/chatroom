package com.chatroom.controller;

import com.chatroom.dto.MessageDTO;
import com.chatroom.dto.MessageSearchResult;
import com.chatroom.dto.Result;
import com.chatroom.dto.SendMessageRequest;
import com.chatroom.service.MessageSearchService;
import com.chatroom.service.MessageService;
import com.chatroom.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final MessageSearchService messageSearchService;

    /**
     * 获取消息
     */
    @GetMapping("/{id}")
    public Result<MessageDTO> getMessage(@PathVariable Long id) {
        try {
            MessageDTO message = messageService.getMessageById(id);
            if (message != null) {
                return Result.success(message);
            } else {
                return Result.error("消息不存在");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取聊天室的消息（分页）
     */
    @GetMapping("/chatroom/{chatroomId}")
    public Result<List<MessageDTO>> getChatroomMessages(
            @PathVariable Long chatroomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            List<MessageDTO> messages = messageService.getChatroomMessages(chatroomId, page, size);
            return Result.success(messages);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取聊天室的所有消息
     */
    @GetMapping("/chatroom/{chatroomId}/all")
    public Result<List<MessageDTO>> getAllChatroomMessages(@PathVariable Long chatroomId) {
        try {
            List<MessageDTO> messages = messageService.getAllChatroomMessages(chatroomId);
            return Result.success(messages);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户发送的消息
     */
    @GetMapping("/user/{userId}")
    public Result<List<MessageDTO>> getUserMessages(@PathVariable Long userId) {
        try {
            List<MessageDTO> messages = messageService.getUserMessages(userId);
            return Result.success(messages);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 发送消息
     */
    @PostMapping
    public Result<MessageDTO> sendMessage(@RequestBody SendMessageRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            if (userId == null) {
                return Result.error("请先登录");
            }
            
            MessageDTO message = messageService.sendMessage(
                request.getChatroomId(),
                userId,
                request.getContent()
            );
            return Result.success("发送成功", message);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 撤回消息
     */
    @PostMapping("/{id}/retract")
    public Result<Void> retractMessage(@PathVariable Long id) {
        // 只有消息发送者或管理员可以撤回消息
        MessageDTO message = messageService.getMessageById(id);
        if (message == null) {
            return Result.error("消息不存在");
        }
        if (!SecurityUtils.isSelfOrAdmin(message.getSenderId())) {
            return Result.error("无权限操作");
        }
        try {
            messageService.retractMessage(id);
            return Result.success("撤回成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 搜索消息（基于ES全文检索）
     */
    @GetMapping("/search")
    public Result<List<MessageSearchResult>> searchMessages(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long chatroomId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int from,
            @RequestParam(defaultValue = "20") int size) {
        try {
            List<MessageSearchResult> results = messageSearchService.searchMessages(
                keyword, chatroomId, startTime, endTime, from, size
            );
            return Result.success(results);
        } catch (Exception e) {
            return Result.error("搜索失败: " + e.getMessage());
        }
    }
}
