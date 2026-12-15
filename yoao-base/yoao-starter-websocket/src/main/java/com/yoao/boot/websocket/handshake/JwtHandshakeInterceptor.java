package com.yoao.boot.websocket.handshake;

import com.yoao.boot.websocket.registry.WebSocketPrincipal;
import java.util.Map;
import java.util.UUID;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

/**
 * JWT WebSocket握手拦截器。
 */
@Component
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    public static final String ATTR_PRINCIPAL = "wsPrincipal";

    /**
     * 握手前处理。
     */
    @Override
    public boolean beforeHandshake(ServerHttpRequest request,
                                   ServerHttpResponse response,
                                   WebSocketHandler wsHandler,
                                   Map<String, Object> attributes) {
        if (!(request instanceof ServletServerHttpRequest)) {
            return false;
        }
        HttpServletRequest servletRequest = ((ServletServerHttpRequest) request).getServletRequest();
        attributes.put(ATTR_PRINCIPAL, WebSocketPrincipal.anonymous(resolveClientName(servletRequest)));
        return true;
    }

    /**
     * 握手后处理。
     */
    @Override
    public void afterHandshake(ServerHttpRequest request,
                               ServerHttpResponse response,
                               WebSocketHandler wsHandler,
                               Exception exception) {
    }

    private String resolveClientName(HttpServletRequest request) {
        String remote = request.getRemoteAddr();
        if (remote == null || remote.trim().isEmpty()) {
            remote = "anonymous";
        }
        return "ws_" + remote.replace(':', '_') + "_" + UUID.randomUUID().toString().replace("-", "");
    }
}