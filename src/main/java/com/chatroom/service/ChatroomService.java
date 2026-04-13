package com.chatroom.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chatroom.dto.ChatroomDTO;
import com.chatroom.dto.MemberDTO;
import com.chatroom.dto.UserDTO;
import com.chatroom.entity.Chatroom;
import com.chatroom.entity.ChatroomMember;
import com.chatroom.entity.User;
import com.chatroom.mapper.ChatroomMapper;
import com.chatroom.mapper.ChatroomMemberMapper;
import com.chatroom.mapper.UserMapper;
import com.chatroom.util.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatroomService extends ServiceImpl<ChatroomMapper, Chatroom> {

    private final ChatroomMemberMapper memberMapper;
    private final UserService userService;
    private final UserMapper userMapper;

    public ChatroomService(ChatroomMemberMapper memberMapper, UserService userService, UserMapper userMapper) {
        this.memberMapper = memberMapper;
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @Transactional
    public ChatroomDTO createChatroom(Chatroom chatroom) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        chatroom.setOwnerId(currentUserId);
        save(chatroom);

        ChatroomMember owner = new ChatroomMember();
        owner.setChatroomId(chatroom.getId());
        owner.setUserId(chatroom.getOwnerId());
        owner.setRole(2);
        owner.setStatus(1);
        memberMapper.insert(owner);

        return convertToDTO(chatroom);
    }

    public ChatroomDTO getChatroomById(Long id) {
        Chatroom chatroom = getById(id);
        return chatroom != null ? convertToDTO(chatroom) : null;
    }

    public List<ChatroomDTO> getAllChatrooms() {
        return list().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ChatroomDTO> getPublicChatrooms() {
        LambdaQueryWrapper<Chatroom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Chatroom::getType, 0);
        return list(wrapper).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ChatroomDTO updateChatroom(Long id, Chatroom chatroom) {
        if (!SecurityUtils.isAdmin()) {
            checkChatroomAdminOrOwner(id, SecurityUtils.getCurrentUserId());
        }
        chatroom.setId(id);
        updateById(chatroom);
        return convertToDTO(chatroom);
    }

    @Transactional
    public void deleteChatroom(Long id) {
        if (!SecurityUtils.isAdmin()) {
            checkChatroomOwner(id, SecurityUtils.getCurrentUserId());
        }
        removeById(id);
    }

    @Transactional
    public void joinChatroom(Long chatroomId, Long userId) {
        if (!SecurityUtils.isSelfOrAdmin(userId)) {
            throw new RuntimeException("无权代替他人加入聊天室");
        }

        Chatroom chatroom = getById(chatroomId);
        if (chatroom == null) {
            throw new RuntimeException("聊天室不存在");
        }

        ChatroomMember existingMember = memberMapper.findByChatroomIdAndUserId(chatroomId, userId);
        if (existingMember != null && existingMember.getStatus() == 1) {
            throw new RuntimeException("用户已在聊天室中");
        }

        long currentCount = memberMapper.countByChatroomIdAndStatus(chatroomId, 1);
        if (currentCount >= chatroom.getMaxMembers()) {
            throw new RuntimeException("聊天室已满");
        }

        if (existingMember != null && existingMember.getStatus() == 0) {
            existingMember.setStatus(1);
            existingMember.setRole(0);
            memberMapper.updateById(existingMember);
        } else {
            ChatroomMember member = new ChatroomMember();
            member.setChatroomId(chatroomId);
            member.setUserId(userId);
            member.setRole(0);
            member.setStatus(1);
            memberMapper.insert(member);
        }
    }

    @Transactional
    public void leaveChatroom(Long chatroomId, Long userId) {
        if (!SecurityUtils.isSelfOrAdmin(userId)) {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            checkChatroomAdminOrOwner(chatroomId, currentUserId);
        }
        ChatroomMember member = memberMapper.findByChatroomIdAndUserId(chatroomId, userId);
        if (member == null) {
            throw new RuntimeException("用户不在聊天室中");
        }
        member.setStatus(0);
        memberMapper.updateById(member);
    }

    public List<Long> getChatroomMembers(Long chatroomId) {
        return memberMapper.findByChatroomId(chatroomId).stream()
                .map(ChatroomMember::getUserId)
                .collect(Collectors.toList());
    }

    public List<MemberDTO> getChatroomMembersWithInfo(Long chatroomId) {
        List<ChatroomMember> members = memberMapper.findByChatroomIdAndStatus(chatroomId, 1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        return members.stream().map(member -> {
            MemberDTO dto = new MemberDTO();
            dto.setId(member.getId());
            dto.setUserId(member.getUserId());
            dto.setRole(member.getRole());
            dto.setStatus(member.getStatus());
            if (member.getJoinTime() != null) {
                dto.setJoinTime(member.getJoinTime().format(formatter));
            }
            
            User user = userMapper.selectById(member.getUserId());
            if (user != null) {
                dto.setUsername(user.getUsername());
                dto.setNickname(user.getNickname());
            }
            
            return dto;
        }).collect(Collectors.toList());
    }

    public List<Long> getUserJoinedChatrooms(Long userId) {
        return memberMapper.findByUserId(userId).stream()
                .filter(m -> m.getStatus() == 1)
                .map(ChatroomMember::getChatroomId)
                .collect(Collectors.toList());
    }

    private ChatroomDTO convertToDTO(Chatroom chatroom) {
        ChatroomDTO dto = new ChatroomDTO();
        dto.setId(chatroom.getId());
        dto.setName(chatroom.getName());
        dto.setDescription(chatroom.getDescription());
        dto.setOwnerId(chatroom.getOwnerId());

        UserDTO owner = userService.getUserById(chatroom.getOwnerId());
        if (owner != null) {
            dto.setOwnerName(owner.getNickname() != null ? owner.getNickname() : owner.getUsername());
        }

        dto.setMaxMembers(chatroom.getMaxMembers());
        dto.setType(chatroom.getType());
        dto.setStatus(chatroom.getStatus());

        long memberCount = memberMapper.countByChatroomIdAndStatus(chatroom.getId(), 1);
        dto.setMemberCount((int) memberCount);

        return dto;
    }

    private void checkChatroomAdminOrOwner(Long chatroomId, Long userId) {
        ChatroomMember member = memberMapper.findByChatroomIdAndUserId(chatroomId, userId);
        if (member == null) {
            throw new RuntimeException("无权限：您不是该聊天室的成员");
        }
        if (member.getRole() < 1) {
            throw new RuntimeException("无权限：需要管理员或群主权限");
        }
    }

    private void checkChatroomOwner(Long chatroomId, Long userId) {
        ChatroomMember member = memberMapper.findByChatroomIdAndUserId(chatroomId, userId);
        if (member == null) {
            throw new RuntimeException("无权限：您不是该聊天室的成员");
        }
        if (member.getRole() < 2) {
            throw new RuntimeException("无权限：需要群主权限");
        }
    }
}