package com.chatroom.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class WebSocketEventListener {

    private final SimpMessagingTemplate messagingTemplate;

    private final Map<String, Long> sessionUserMap = new ConcurrentHashMap<>();

    public WebSocketEventListener(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void handleSessionConnected(SessionConnectedEvent event) {
        SimpMessageHeaderAccessor headers = SimpMessageHeaderAccessor.wrap(event.getMessage());
        String sessionId = headers.getSessionId();
        log.info("WebSocket连接建立: sessionId={}", sessionId);
    }

    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        SimpMessageHeaderAccessor headers = SimpMessageHeaderAccessor.wrap(event.getMessage());
        String sessionId = headers.getSessionId();
        Long userId = sessionUserMap.remove(sessionId);

        if (userId != null) {
            log.info("用户离线: userId={}, sessionId={}", userId, sessionId);
            Map<String, Object> statusMsg = new HashMap<>();
            statusMsg.put("type", "offline");
            statusMsg.put("userId", userId);
            messagingTemplate.convertAndSend("/topic/user/status", statusMsg);
        }
    }

    public void registerUser(String sessionId, Long userId) {
        sessionUserMap.put(sessionId, userId);
        log.info("用户会话注册: userId={}, sessionId={}", userId, sessionId);
        Map<String, Object> statusMsg = new HashMap<>();
        statusMsg.put("type", "online");
        statusMsg.put("userId", userId);
        messagingTemplate.convertAndSend("/topic/user/status", statusMsg);
    }
}