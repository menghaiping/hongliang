package com.yoao.boot.websocket.message;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

/**
 * WebSocket入站消息模型。
 */
@Data
public class WebSocketInboundMessage {

    /**
     * 类型。
     */
    private String type;

    /**
     * 载荷数据。
     */
    private JsonNode payload;
}