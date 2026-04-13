package com.chatroom.dto;

import lombok.Data;

@Data
public class SendMessageRequest {
    private Long chatroomId;
    private String content;
}
