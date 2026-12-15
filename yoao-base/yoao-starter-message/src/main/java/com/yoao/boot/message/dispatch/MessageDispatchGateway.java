package com.yoao.boot.message.dispatch;

import com.yoao.boot.message.model.ChannelMessageSendRequest;
import com.yoao.boot.message.model.MessageChannel;
import com.yoao.boot.message.sender.MessageSender;
import com.yoao.boot.mq.RocketMqSendConfig;

/**
 * 消息投递网关接口。
 */
public interface MessageDispatchGateway {

    /**
     * 字段：field。
     */
    void dispatch(MessageChannel channel, ChannelMessageSendRequest request, MessageSender sender);

    /**
     * 投递消息。
     */
    default void dispatch(MessageChannel channel,
                          ChannelMessageSendRequest request,
                          MessageSender sender,
                          MessageDispatchOptions options) {
        dispatch(channel, request, sender);
    }

    /**
     * 投递消息。
     */
    default void dispatch(MessageChannel channel,
                          ChannelMessageSendRequest request,
                          MessageSender sender,
                          RocketMqSendConfig config) {
        dispatch(channel, request, sender);
    }
}
