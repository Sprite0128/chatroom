package com.chatroom.document;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 消息文档 - 用于ES索引
 * 对应MySQL中的message表
 */
@Data
public class MessageDocument {

    /** 消息ID */
    private Long id;

    /** 聊天室ID */
    private Long chatroomId;

    /** 发送者ID */
    private Long senderId;

    /** 发送者用户名 */
    private String senderUsername;

    /** 消息内容 */
    private String content;

    /** 消息类型 */
    private Integer messageType;

    /** 创建时间 */
    private LocalDateTime createdTime;

    /** 索引名称 */
    public static final String INDEX_NAME = "chat_messages";
}
