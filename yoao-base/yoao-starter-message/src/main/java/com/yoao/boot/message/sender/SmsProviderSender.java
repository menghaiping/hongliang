package com.yoao.boot.message.sender;

import com.yoao.boot.message.model.ChannelMessageSendRequest;

/**
 * 短信服务商发送器接口。
 */
public interface SmsProviderSender {

    /**
     * 字段：field。
     */
    String provider();

    /**
     * 字段：field。
     */
    void send(ChannelMessageSendRequest request);
}
