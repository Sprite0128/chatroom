package com.chatroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chatroom.entity.ChatroomMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChatroomMemberMapper extends BaseMapper<ChatroomMember> {

    @Select("SELECT * FROM chatroom_member WHERE chatroom_id = #{chatroomId}")
    List<ChatroomMember> findByChatroomId(@Param("chatroomId") Long chatroomId);

    @Select("SELECT * FROM chatroom_member WHERE chatroom_id = #{chatroomId} AND status = #{status}")
    List<ChatroomMember> findByChatroomIdAndStatus(@Param("chatroomId") Long chatroomId, @Param("status") Integer status);

    @Select("SELECT * FROM chatroom_member WHERE user_id = #{userId}")
    List<ChatroomMember> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM chatroom_member WHERE chatroom_id = #{chatroomId} AND user_id = #{userId}")
    ChatroomMember findByChatroomIdAndUserId(@Param("chatroomId") Long chatroomId, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM chatroom_member WHERE chatroom_id = #{chatroomId} AND status = #{status}")
    long countByChatroomIdAndStatus(@Param("chatroomId") Long chatroomId, @Param("status") Integer status);

    @Select("SELECT EXISTS(SELECT 1 FROM chatroom_member WHERE chatroom_id = #{chatroomId} AND user_id = #{userId} AND status = 1)")
    boolean existsByChatroomIdAndUserId(@Param("chatroomId") Long chatroomId, @Param("userId") Long userId);
}