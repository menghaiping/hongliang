package com.yoao.boot.websocket.message;

import com.yoao.boot.websocket.registry.WebSocketPrincipal;

/**
 * WebSocket消息处理器接口。
 */
public interface WebSocketMessageHandler {

    boolean supports(String messageType);

    void handle(WebSocketPrincipal principal, WebSocketInboundMessage message);
}