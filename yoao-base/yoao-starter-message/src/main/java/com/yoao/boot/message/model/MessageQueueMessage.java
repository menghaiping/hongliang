package com.yoao.boot.message.model;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 队列消息体。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageQueueMessage implements Serializable {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 消息渠道。
     */
    private String channel;

    /**
     * 字段：request。
     */
    private ChannelMessageSendRequest request;
}
