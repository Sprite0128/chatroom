package com.chatroom.controller;

import com.chatroom.dto.ChatroomDTO;
import com.chatroom.dto.MemberDTO;
import com.chatroom.dto.Result;
import com.chatroom.entity.Chatroom;
import com.chatroom.service.ChatroomService;
import com.chatroom.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 聊天室控制器
 */
@RestController
@RequestMapping("/api/chatrooms")
@RequiredArgsConstructor
public class ChatroomController {

    private final ChatroomService chatroomService;

    /**
     * 创建聊天室
     */
    @PostMapping
    public Result<ChatroomDTO> createChatroom(@RequestBody Chatroom chatroom) {
        // 所有登录用户都可以创建聊天室
        try {
            ChatroomDTO created = chatroomService.createChatroom(chatroom);
            return Result.success("创建成功", created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取聊天室信息
     */
    @GetMapping("/{id}")
    public Result<ChatroomDTO> getChatroom(@PathVariable Long id) {
        try {
            ChatroomDTO chatroom = chatroomService.getChatroomById(id);
            if (chatroom != null) {
                return Result.success(chatroom);
            } else {
                return Result.error("聊天室不存在");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取所有聊天室
     */
    @GetMapping
    public Result<List<ChatroomDTO>> getAllChatrooms() {
        try {
            List<ChatroomDTO> chatrooms = chatroomService.getAllChatrooms();
            return Result.success(chatrooms);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取公开聊天室
     */
    @GetMapping("/public")
    public Result<List<ChatroomDTO>> getPublicChatrooms() {
        try {
            List<ChatroomDTO> chatrooms = chatroomService.getPublicChatrooms();
            return Result.success(chatrooms);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新聊天室
     */
    @PutMapping("/{id}")
    public Result<ChatroomDTO> updateChatroom(@PathVariable Long id, @RequestBody Chatroom chatroom) {
        // 只有聊天室所有者或管理员可以更新聊天室
        ChatroomDTO existing = chatroomService.getChatroomById(id);
        if (existing == null) {
            return Result.error("聊天室不存在");
        }
        if (!SecurityUtils.isSelfOrAdmin(existing.getOwnerId())) {
            return Result.error("无权限操作");
        }
        try {
            ChatroomDTO updated = chatroomService.updateChatroom(id, chatroom);
            return Result.success("更新成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除聊天室
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteChatroom(@PathVariable Long id) {
        // 只有聊天室所有者或管理员可以删除聊天室
        ChatroomDTO existing = chatroomService.getChatroomById(id);
        if (existing == null) {
            return Result.error("聊天室不存在");
        }
        if (!SecurityUtils.isSelfOrAdmin(existing.getOwnerId())) {
            return Result.error("无权限操作");
        }
        try {
            chatroomService.deleteChatroom(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 加入聊天室
     */
    @PostMapping("/{chatroomId}/members/{userId}")
    public Result<Void> joinChatroom(@PathVariable Long chatroomId, @PathVariable Long userId) {
        if (!SecurityUtils.isSelfOrAdmin(userId)) {
            return Result.error("无权限操作");
        }
        try {
            chatroomService.joinChatroom(chatroomId, userId);
            return Result.success("加入成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 退出聊天室
     */
    @DeleteMapping("/{chatroomId}/members/{userId}")
    public Result<Void> leaveChatroom(@PathVariable Long chatroomId, @PathVariable Long userId) {
        if (!SecurityUtils.isSelfOrAdmin(userId)) {
            return Result.error("无权限操作");
        }
        try {
            chatroomService.leaveChatroom(chatroomId, userId);
            return Result.success("退出成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取聊天室成员
     */
    @GetMapping("/{chatroomId}/members")
    public Result<List<MemberDTO>> getChatroomMembers(@PathVariable Long chatroomId) {
        try {
            List<MemberDTO> members = chatroomService.getChatroomMembersWithInfo(chatroomId);
            return Result.success(members);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户已加入的聊天室ID列表
     */
    @GetMapping("/members/user/{userId}")
    public Result<List<Long>> getUserJoinedChatrooms(@PathVariable Long userId) {
        try {
            List<Long> chatroomIds = chatroomService.getUserJoinedChatrooms(userId);
            return Result.success(chatroomIds);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
