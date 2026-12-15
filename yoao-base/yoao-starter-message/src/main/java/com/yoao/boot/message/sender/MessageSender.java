package com.yoao.boot.message.sender;

import com.yoao.boot.message.model.ChannelMessageSendRequest;
import com.yoao.boot.message.model.MessageChannel;

/**
 * 渠道发送器接口。
 */
public interface MessageSender {

    /**
     * 字段：field。
     */
    MessageChannel channel();

    /**
     * 字段：field。
     */
    void send(ChannelMessageSendRequest request);
}
