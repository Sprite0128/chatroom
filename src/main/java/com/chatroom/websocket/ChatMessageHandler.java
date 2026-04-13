package com.chatroom.websocket;

import com.chatroom.dto.MessageDTO;
import com.chatroom.entity.Message;
import com.chatroom.service.MessageService;
import com.chatroom.service.MessageSearchService;
import com.chatroom.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatMessageHandler {

    private final MessageService messageService;
    private final MessageSearchService messageSearchService;
    private final UserService userService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.sendMessage")
    public void sendMessage(MessageDTO messageDTO) {
        log.info("收到消息: chatroomId={}, senderId={}, content={}",
                messageDTO.getChatroomId(), messageDTO.getSenderId(), messageDTO.getContent());

        Message message = new Message();
        message.setChatroomId(messageDTO.getChatroomId());
        message.setSenderId(messageDTO.getSenderId());
        message.setContent(messageDTO.getContent());
        message.setMessageType(messageDTO.getMessageType());
        message.setReplyTo(messageDTO.getReplyTo());

        Message savedMessage = messageService.saveMessage(message);

        // 同步索引到ES
        String senderName = messageDTO.getSenderName() != null ? messageDTO.getSenderName() : "未知用户";
        messageSearchService.indexMessage(savedMessage, senderName);

        MessageDTO response = new MessageDTO();
        response.setId(savedMessage.getId());
        response.setChatroomId(savedMessage.getChatroomId());
        response.setSenderId(savedMessage.getSenderId());
        response.setSenderName(messageDTO.getSenderName());
        response.setContent(savedMessage.getContent());
        response.setMessageType(savedMessage.getMessageType());
        response.setReplyTo(savedMessage.getReplyTo());
        response.setStatus(savedMessage.getStatus());
        response.setCreatedTime(savedMessage.getCreatedTime());

        sendToChatroom(messageDTO.getChatroomId(), response);
    }

    @MessageMapping("/chat.register")
    public void registerUser(MessageDTO messageDTO) {
        log.info("用户注册上线: userId={}, username={}",
                messageDTO.getSenderId(), messageDTO.getSenderName());

        Map<String, Object> statusMsg = new HashMap<>();
        statusMsg.put("type", "online");
        statusMsg.put("userId", messageDTO.getSenderId());
        statusMsg.put("username", messageDTO.getSenderName());
        messagingTemplate.convertAndSend("/topic/user/status", statusMsg);
    }

    @MessageMapping("/chat.addUser")
    public void addUser(MessageDTO messageDTO) {
        log.info("用户加入: userId={}, chatroomId={}",
                messageDTO.getSenderId(), messageDTO.getChatroomId());

        Map<String, Object> memberEvent = new HashMap<>();
        memberEvent.put("type", "join");
        memberEvent.put("userId", messageDTO.getSenderId());
        memberEvent.put("username", messageDTO.getSenderName());
        messagingTemplate.convertAndSend(
                "/topic/chatroom/" + messageDTO.getChatroomId() + "/members",
                memberEvent
        );

        Message systemMsg = new Message();
        systemMsg.setChatroomId(messageDTO.getChatroomId());
        systemMsg.setSenderId(messageDTO.getSenderId());
        systemMsg.setContent(messageDTO.getSenderName() + " 加入了聊天室");
        systemMsg.setMessageType(1);
        systemMsg.setStatus(1);
        messageService.saveMessage(systemMsg);

        MessageDTO systemMessageDTO = new MessageDTO();
        systemMessageDTO.setChatroomId(messageDTO.getChatroomId());
        systemMessageDTO.setSenderId(messageDTO.getSenderId());
        systemMessageDTO.setSenderName("系统");
        systemMessageDTO.setContent(messageDTO.getSenderName() + " 加入了聊天室");
        systemMessageDTO.setMessageType(1);
        systemMessageDTO.setStatus(1);
        systemMessageDTO.setCreatedTime(systemMsg.getCreatedTime());
        sendToChatroom(messageDTO.getChatroomId(), systemMessageDTO);
    }

    @MessageMapping("/chat.leave")
    public void leaveChatroom(MessageDTO messageDTO) {
        log.info("用户离开: userId={}, chatroomId={}",
                messageDTO.getSenderId(), messageDTO.getChatroomId());

        Map<String, Object> memberEvent = new HashMap<>();
        memberEvent.put("type", "leave");
        memberEvent.put("userId", messageDTO.getSenderId());
        memberEvent.put("username", messageDTO.getSenderName());
        messagingTemplate.convertAndSend(
                "/topic/chatroom/" + messageDTO.getChatroomId() + "/members",
                memberEvent
        );

        Message systemMsg = new Message();
        systemMsg.setChatroomId(messageDTO.getChatroomId());
        systemMsg.setSenderId(messageDTO.getSenderId());
        systemMsg.setContent(messageDTO.getSenderName() + " 离开了聊天室");
        systemMsg.setMessageType(1);
        systemMsg.setStatus(1);
        messageService.saveMessage(systemMsg);

        MessageDTO systemMessageDTO = new MessageDTO();
        systemMessageDTO.setChatroomId(messageDTO.getChatroomId());
        systemMessageDTO.setSenderId(messageDTO.getSenderId());
        systemMessageDTO.setSenderName("系统");
        systemMessageDTO.setContent(messageDTO.getSenderName() + " 离开了聊天室");
        systemMessageDTO.setMessageType(1);
        systemMessageDTO.setStatus(1);
        systemMessageDTO.setCreatedTime(systemMsg.getCreatedTime());
        sendToChatroom(messageDTO.getChatroomId(), systemMessageDTO);
    }

    private void sendToChatroom(Long chatroomId, MessageDTO messageDTO) {
        messagingTemplate.convertAndSend("/topic/chatroom/" + chatroomId, messageDTO);
    }
}