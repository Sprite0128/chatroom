package com.chatroom.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chatroom.dto.MessageDTO;
import com.chatroom.dto.UserDTO;
import com.chatroom.entity.Message;
import com.chatroom.mapper.MessageMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageService extends ServiceImpl<MessageMapper, Message> implements com.baomidou.mybatisplus.extension.service.IService<Message> {

    private final UserService userService;
    private final MessageSearchService messageSearchService;

    public MessageService(UserService userService, MessageSearchService messageSearchService) {
        this.userService = userService;
        this.messageSearchService = messageSearchService;
    }

    @Transactional
    public Message saveMessage(Message message) {
        save(message);
        return message;
    }

    @Transactional
    public MessageDTO sendMessage(Long chatroomId, Long senderId, String content) {
        Message message = new Message();
        message.setChatroomId(chatroomId);
        message.setSenderId(senderId);
        message.setContent(content);
        message.setMessageType(1);
        message.setStatus(1);
        save(message);
        System.out.println("===== MessageService.sendMessage called, messageId=" + message.getId() + " =====");

        // 同步索引到ES
        UserDTO sender = userService.getUserById(senderId);
        String senderName = sender != null ?
            (sender.getNickname() != null ? sender.getNickname() : sender.getUsername()) : "未知用户";
        System.out.println("===== Calling indexMessage for messageId=" + message.getId() + " =====");
        messageSearchService.indexMessage(message, senderName);

        return convertToDTO(message);
    }

    public MessageDTO getMessageById(Long id) {
        Message message = getById(id);
        return message != null ? convertToDTO(message) : null;
    }

    public List<MessageDTO> getChatroomMessages(Long chatroomId, int page, int size) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getChatroomId, chatroomId)
                .orderByDesc(Message::getCreatedTime);
        List<Message> messages = list(wrapper);
        int start = page * size;
        int end = Math.min(start + size, messages.size());
        if (start >= messages.size()) {
            return Collections.emptyList();
        }
        return messages.subList(start, end).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MessageDTO> getAllChatroomMessages(Long chatroomId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getChatroomId, chatroomId)
                .orderByAsc(Message::getCreatedTime);
        return list(wrapper).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MessageDTO> getUserMessages(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getSenderId, userId);
        return list(wrapper).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void retractMessage(Long messageId) {
        Message message = getById(messageId);
        if (message == null) {
            throw new RuntimeException("消息不存在");
        }
        message.setStatus(0);
        updateById(message);

        // 从ES索引中删除
        messageSearchService.deleteMessage(messageId);
    }

    private MessageDTO convertToDTO(Message message) {
        MessageDTO dto = new MessageDTO();
        dto.setId(message.getId());
        dto.setChatroomId(message.getChatroomId());
        dto.setSenderId(message.getSenderId());
        dto.setContent(message.getContent());
        dto.setMessageType(message.getMessageType());
        dto.setReplyTo(message.getReplyTo());
        dto.setStatus(message.getStatus());
        dto.setCreatedTime(message.getCreatedTime());

        UserDTO sender = userService.getUserById(message.getSenderId());
        if (sender != null) {
            dto.setSenderName(sender.getNickname() != null ? sender.getNickname() : sender.getUsername());
            dto.setSenderAvatar(sender.getAvatar());
        }

        return dto;
    }
}