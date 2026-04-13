package com.chatroom.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("chatroom_member")
public class ChatroomMember {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long chatroomId;

    private Long userId;

    private Integer role;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime joinTime;

    private Integer status;
}