package com.chatroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chatroom.entity.GameScore;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GameScoreMapper extends BaseMapper<GameScore> {
}
