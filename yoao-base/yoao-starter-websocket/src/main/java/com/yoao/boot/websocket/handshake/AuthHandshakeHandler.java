package com.yoao.boot.websocket.handshake;

import com.yoao.boot.websocket.registry.WebSocketPrincipal;
import java.security.Principal;
import java.util.Map;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

/**
 * 握手处理器。
 */
@Component
public class AuthHandshakeHandler extends DefaultHandshakeHandler {

    /**
     * 解析当前用户。
     */
    @Override
    protected Principal determineUser(ServerHttpRequest request,
                                      WebSocketHandler wsHandler,
                                      Map<String, Object> attributes) {
        Object principal = attributes.get(JwtHandshakeInterceptor.ATTR_PRINCIPAL);
        return principal instanceof WebSocketPrincipal ? (WebSocketPrincipal) principal : null;
    }
}