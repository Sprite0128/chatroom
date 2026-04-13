package com.chatroom.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("game_score")
public class GameScore {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String username;

    private String gameType;

    private Integer score;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
}
