package com.yoao.boot.websocket.registry;

import java.security.Principal;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * WebSocket用户标识。
 */
@Getter
@AllArgsConstructor
public class WebSocketPrincipal implements Principal {

    private final Long userId;
    private final String account;
    private final String username;

    public static WebSocketPrincipal anonymous(String name) {
        return new WebSocketPrincipal(null, name, name);
    }

    /**
     * 获取名称。
     */
    @Override
    public String getName() {
        return userId == null ? username : String.valueOf(userId);
    }
}