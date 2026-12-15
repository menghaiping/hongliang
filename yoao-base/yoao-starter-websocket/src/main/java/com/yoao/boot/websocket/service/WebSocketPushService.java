package com.yoao.boot.websocket.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoao.boot.websocket.message.WebSocketMessage;
import com.yoao.boot.websocket.registry.WebSocketUserRegistry;
import java.io.IOException;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

/**
 * WebSocket推送服务。
 */
@Service
public class WebSocketPushService {

    private final WebSocketUserRegistry userRegistry;
    private final ObjectMapper objectMapper;

    public WebSocketPushService(WebSocketUserRegistry userRegistry, ObjectMapper objectMapper) {
        this.userRegistry = userRegistry;
        this.objectMapper = objectMapper;
    }

    /**
     * 推送到指定用户。
     */
    public void sendToUser(Long userId, String type, Object payload) {
        for (WebSocketSession session : userRegistry.getSessionsByUserId(userId)) {
            send(session, type, payload);
        }
    }

    /**
     * 广播数据。
     */
    public void broadcast(String type, Object payload) {
        for (WebSocketSession session : userRegistry.getAllSessions()) {
            send(session, type, payload);
        }
    }

    /**
     * 发送数据。
     */
    public void send(WebSocketSession session, String type, Object payload) {
        if (session == null || !session.isOpen()) {
            return;
        }
        try {
            WebSocketMessage<Object> message = new WebSocketMessage<Object>(type, payload, LocalDateTime.now());
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(message)));
        } catch (IOException ignored) {
        }
    }
}