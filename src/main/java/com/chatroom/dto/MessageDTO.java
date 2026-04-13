package com.chatroom.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息数据传输对象
 */
@Data
public class MessageDTO {

    private Long id;
    private Long chatroomId;
    private Long senderId;
    private String senderName;
    private String senderAvatar;
    private String content;
    private Integer messageType;
    private Long replyTo;
    private Integer status;
    private LocalDateTime createdTime;
}
