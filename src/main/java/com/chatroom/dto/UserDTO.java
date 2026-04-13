package com.chatroom.dto;

import lombok.Data;

/**
 * 用户数据传输对象
 */
@Data
public class UserDTO {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String email;
    private String phone;
    private Integer status;
    private String role;
}
