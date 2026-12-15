package com.yoao.boot.websocket.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * WebSocket配置属性。
 */
@Data
@ConfigurationProperties(prefix = "app.websocket")
public class WebSocketProperties {

    /**
     * 端点。
     */
    private String endpoint = "/ws";

    /**
     * 允许的来源。
     */
    private String allowedOrigins = "*";

    /**
     * 心跳间隔秒数。
     */
    private long heartbeatSeconds = 30;

    /**
     * 是否启用SockJS。
     */
    private boolean enableSockjs = false;
}