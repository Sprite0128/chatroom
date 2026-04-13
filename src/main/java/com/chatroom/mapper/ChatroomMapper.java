package com.chatroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chatroom.entity.Chatroom;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatroomMapper extends BaseMapper<Chatroom> {
}