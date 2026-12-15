package com.yoao.boot.websocket.registry;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * WebSocket会话信息对象。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketSessionInfo {

    /**
     * 会话ID。
     */
    private String sessionId;

    /**
     * 用户ID。
     */
    private Long userId;

    /**
     * 账号。
     */
    private String account;

    /**
     * 用户名。
     */
    private String username;

    /**
     * 连接时间。
     */
    private LocalDateTime connectedAt;
}