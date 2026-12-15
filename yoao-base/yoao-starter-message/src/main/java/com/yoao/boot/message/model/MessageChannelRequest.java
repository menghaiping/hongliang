package com.yoao.boot.message.model;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 业务侧渠道请求。
 */
@Data
@NoArgsConstructor
public class MessageChannelRequest implements Serializable {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 消息渠道。
     */
    private MessageChannel channel;

    /**
     * 接收人标识。
     */
    private String recipient;

    /**
     * 字段：provider。
     */
    private String provider;

    /**
     * 扩展属性。
     */
    private Map<String, String> attributes = new LinkedHashMap<String, String>();

    /**
     * 构造方法。
     */
    public MessageChannelRequest(MessageChannel channel, String recipient) {
        this.channel = channel;
        this.recipient = recipient;
    }

    /**
     * 快捷创建请求对象。
     */
    public static MessageChannelRequest of(MessageChannel channel, String recipient) {
        return new MessageChannelRequest(channel, recipient);
    }
}
