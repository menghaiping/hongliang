package com.yoao.boot.websocket.message;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * WebSocket消息模型。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessage<T> {

    /**
     * 类型。
     */
    private String type;

    /**
     * 载荷数据。
     */
    private T payload;

    /**
     * 时间戳。
     */
    private LocalDateTime timestamp;
}