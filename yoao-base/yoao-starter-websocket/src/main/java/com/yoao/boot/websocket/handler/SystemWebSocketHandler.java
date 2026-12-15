package com.yoao.boot.websocket.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoao.boot.websocket.handshake.JwtHandshakeInterceptor;
import com.yoao.boot.websocket.message.DefaultWebSocketMessageDispatcher;
import com.yoao.boot.websocket.message.WebSocketInboundMessage;
import com.yoao.boot.websocket.registry.WebSocketPrincipal;
import com.yoao.boot.websocket.registry.WebSocketSessionInfo;
import com.yoao.boot.websocket.registry.WebSocketUserRegistry;
import com.yoao.boot.websocket.service.WebSocketPushService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * 系统WebSocket处理器。
 */
@Component
public class SystemWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;
    private final WebSocketUserRegistry userRegistry;
    private final DefaultWebSocketMessageDispatcher messageDispatcher;
    private final WebSocketPushService pushService;

    public SystemWebSocketHandler(ObjectMapper objectMapper,
                                  WebSocketUserRegistry userRegistry,
                                  DefaultWebSocketMessageDispatcher messageDispatcher,
                                  WebSocketPushService pushService) {
        this.objectMapper = objectMapper;
        this.userRegistry = userRegistry;
        this.messageDispatcher = messageDispatcher;
        this.pushService = pushService;
    }

    /**
     * 连接建立后处理。
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        WebSocketPrincipal principal = principalOf(session);
        if (principal == null) {
            principal = WebSocketPrincipal.anonymous("ws_" + session.getId());
            session.getAttributes().put(JwtHandshakeInterceptor.ATTR_PRINCIPAL, principal);
        }
        userRegistry.register(session, principal);
        pushService.send(session, "connected", new WebSocketSessionInfo(
            session.getId(),
            principal.getUserId(),
            principal.getAccount(),
            principal.getUsername(),
            LocalDateTime.now()
        ));
    }

    /**
     * 处理文本消息。
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        WebSocketPrincipal principal = principalOf(session);
        if (principal == null) {
            principal = WebSocketPrincipal.anonymous("ws_" + session.getId());
            session.getAttributes().put(JwtHandshakeInterceptor.ATTR_PRINCIPAL, principal);
        }
        WebSocketInboundMessage inboundMessage = objectMapper.readValue(message.getPayload(), WebSocketInboundMessage.class);
        if ("ping".equalsIgnoreCase(inboundMessage.getType())) {
            pushService.send(session, "pong", null);
            return;
        }
        boolean handled = messageDispatcher.dispatch(principal, inboundMessage);
        if (!handled) {
            pushService.send(session, "unsupported", inboundMessage.getType());
        }
    }

    /**
     * 处理传输异常。
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        userRegistry.unregister(session);
        closeQuietly(session, CloseStatus.SERVER_ERROR);
    }

    /**
     * 连接关闭后处理。
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        userRegistry.unregister(session);
    }

    /**
     * 是否支持分片消息。
     */
    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    /**
     * 获取会话绑定的用户信息。
     */
    private WebSocketPrincipal principalOf(WebSocketSession session) {
        Object principal = session.getAttributes().get(JwtHandshakeInterceptor.ATTR_PRINCIPAL);
        return principal instanceof WebSocketPrincipal ? (WebSocketPrincipal) principal : null;
    }

    /**
     * 安静关闭连接。
     */
    private void closeQuietly(WebSocketSession session, CloseStatus status) {
        try {
            if (session.isOpen()) {
                session.close(status);
            }
        } catch (Exception ignored) {
        }
    }
}