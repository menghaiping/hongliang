package com.yoao.boot.websocket.config;

import com.yoao.boot.websocket.handler.SystemWebSocketHandler;
import com.yoao.boot.websocket.handshake.AuthHandshakeHandler;
import com.yoao.boot.websocket.handshake.JwtHandshakeInterceptor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket配置类。
 */
@Configuration
@EnableWebSocket
@EnableConfigurationProperties(WebSocketProperties.class)
public class WebSocketConfig implements WebSocketConfigurer {

    private final WebSocketProperties properties;
    private final SystemWebSocketHandler webSocketHandler;
    private final JwtHandshakeInterceptor jwtHandshakeInterceptor;
    private final AuthHandshakeHandler authHandshakeHandler;

    public WebSocketConfig(WebSocketProperties properties,
                           SystemWebSocketHandler webSocketHandler,
                           JwtHandshakeInterceptor jwtHandshakeInterceptor,
                           AuthHandshakeHandler authHandshakeHandler) {
        this.properties = properties;
        this.webSocketHandler = webSocketHandler;
        this.jwtHandshakeInterceptor = jwtHandshakeInterceptor;
        this.authHandshakeHandler = authHandshakeHandler;
    }

    /**
     * 注册WebSocket处理器。
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        if (properties.isEnableSockjs()) {
            registry.addHandler(webSocketHandler, properties.getEndpoint())
                .setAllowedOrigins(properties.getAllowedOrigins())
                .addInterceptors(jwtHandshakeInterceptor)
                .setHandshakeHandler(authHandshakeHandler)
                .withSockJS();
            return;
        }
        registry.addHandler(webSocketHandler, properties.getEndpoint())
            .setAllowedOrigins(properties.getAllowedOrigins())
            .addInterceptors(jwtHandshakeInterceptor)
            .setHandshakeHandler(authHandshakeHandler);
    }
}