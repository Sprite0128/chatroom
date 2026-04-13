package com.chatroom.dto;

import lombok.Data;

@Data
public class MemberDTO {
    private Long id;
    private Long userId;
    private String username;
    private String nickname;
    private Integer role;
    private Integer status;
    private String joinTime;
}
