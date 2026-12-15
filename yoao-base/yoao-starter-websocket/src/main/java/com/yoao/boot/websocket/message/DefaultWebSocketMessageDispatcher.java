package com.yoao.boot.websocket.message;

import com.yoao.boot.websocket.registry.WebSocketPrincipal;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * 默认WebSocket消息dispatcher组件。
 */
@Component
public class DefaultWebSocketMessageDispatcher {

    private final List<WebSocketMessageHandler> handlers;

    public DefaultWebSocketMessageDispatcher(List<WebSocketMessageHandler> handlers) {
        this.handlers = handlers == null ? Collections.<WebSocketMessageHandler>emptyList() : handlers;
    }

    /**
     * 处理数据。
     */
    public boolean dispatch(WebSocketPrincipal principal, WebSocketInboundMessage message) {
        for (WebSocketMessageHandler handler : handlers) {
            if (handler.supports(message.getType())) {
                handler.handle(principal, message);
                return true;
            }
        }
        return false;
    }
}

