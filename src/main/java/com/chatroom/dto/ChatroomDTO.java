package com.chatroom.dto;

import lombok.Data;

/**
 * 聊天室数据传输对象
 */
@Data
public class ChatroomDTO {

    private Long id;
    private String name;
    private String description;
    private Long ownerId;
    private String ownerName;
    private Integer maxMembers;
    private Integer type;
    private Integer status;
    private Integer memberCount;
}
