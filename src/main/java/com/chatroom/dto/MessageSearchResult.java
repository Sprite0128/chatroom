package com.chatroom.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 消息搜索结果DTO
 */
@Data
public class MessageSearchResult {

    /** 消息ID */
    private Long id;

    /** 聊天室ID */
    private Long chatroomId;

    /** 发送者ID */
    private Long senderId;

    /** 发送者用户名 */
    private String senderUsername;

    /** 消息内容（高亮显示） */
    private String content;

    /** 原始内容（未高亮） */
    private String rawContent;

    /** 创建时间 */
    private LocalDateTime createdTime;

    /** 相关性得分 */
    private Double score;
}
