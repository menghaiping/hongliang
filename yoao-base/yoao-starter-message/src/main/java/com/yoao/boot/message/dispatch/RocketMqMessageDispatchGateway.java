package com.yoao.boot.message.dispatch;

import com.yoao.boot.message.model.ChannelMessageSendRequest;
import com.yoao.boot.message.model.MessageChannel;
import com.yoao.boot.message.model.MessageQueueMessage;
import com.yoao.boot.message.sender.MessageSender;
import com.yoao.boot.mq.MessageDestination;
import com.yoao.boot.mq.MessagePublisher;
import com.yoao.boot.mq.RocketMqSendConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * RocketMQ 消息投递网关。
 */
@Component
@Primary
public class RocketMqMessageDispatchGateway implements MessageDispatchGateway {

    /**
     * 日志对象。
     */
    private static final Logger log = LoggerFactory.getLogger(RocketMqMessageDispatchGateway.class);

    /**
     * 默认消息目的地。
     */
    static final MessageDestination MESSAGE_DESTINATION = new MessageDestination("yoao-system-topic", "message");

    /**
     * 消息事件类型。
     */
    static final String MESSAGE_EVENT_TYPE = "MESSAGE_SEND";

    /**
     * MQ 发布器。
     */
    private final MessagePublisher messagePublisher;

    /**
     * 构造方法。
     */
    public RocketMqMessageDispatchGateway(ObjectProvider<MessagePublisher> messagePublisherProvider) {
        this.messagePublisher = messagePublisherProvider.getIfAvailable();
    }

    /**
     * 使用默认 MQ 配置投递消息。
     */
    @Override
    public void dispatch(MessageChannel channel, ChannelMessageSendRequest request, MessageSender sender) {
        if (!canUseMq(channel)) {
            fallbackToDirect(channel, request, sender, null);
            return;
        }
        messagePublisher.asyncPublish(MESSAGE_DESTINATION, MESSAGE_EVENT_TYPE, new MessageQueueMessage(channel.getCode(), request));
    }

    /**
     * 使用业务自定义投递参数投递消息。
     */
    @Override
    public void dispatch(MessageChannel channel,
                         ChannelMessageSendRequest request,
                         MessageSender sender,
                         MessageDispatchOptions options) {
        if (options == null) {
            dispatch(channel, request, sender);
            return;
        }
        if (options.getMqEnabled() != null && !options.getMqEnabled().booleanValue()) {
            fallbackToDirect(channel, request, sender, "已显式关闭 MQ 投递");
            return;
        }
        if (!canUseMq(channel)) {
            fallbackToDirect(channel, request, sender, null);
            return;
        }
        messagePublisher.asyncPublish(toConfig(options), MESSAGE_EVENT_TYPE, new MessageQueueMessage(channel.getCode(), request));
    }

    /**
     * 使用显式 RocketMQ 配置投递消息。
     */
    @Override
    public void dispatch(MessageChannel channel,
                         ChannelMessageSendRequest request,
                         MessageSender sender,
                         RocketMqSendConfig config) {
        if (config == null) {
            dispatch(channel, request, sender);
            return;
        }
        if (!config.isEnabled()) {
            fallbackToDirect(channel, request, sender, "RocketMQ 发送配置已关闭");
            return;
        }
        if (!canUseMq(channel)) {
            fallbackToDirect(channel, request, sender, null);
            return;
        }
        messagePublisher.asyncPublish(config, MESSAGE_EVENT_TYPE, new MessageQueueMessage(channel.getCode(), request));
    }

    /**
     * 判断当前是否可使用 MQ 投递。
     */
    private boolean canUseMq(MessageChannel channel) {
        if (messagePublisher != null) {
            return true;
        }
        log.warn("未找到 MessagePublisher Bean，消息渠道将回退为直接发送，channel={}", channel == null ? null : channel.getCode());
        return false;
    }

    /**
     * 回退为直接发送。
     */
    private void fallbackToDirect(MessageChannel channel,
                                  ChannelMessageSendRequest request,
                                  MessageSender sender,
                                  String reason) {
        if (StringUtils.hasText(reason)) {
            log.info("消息投递回退为直接发送，channel={}，reason={}",
                channel == null ? null : channel.getCode(),
                reason);
        }
        sender.send(request);
    }

    /**
     * 将业务投递参数转换为 RocketMQ 配置。
     */
    private RocketMqSendConfig toConfig(MessageDispatchOptions options) {
        boolean enabled = options.getMqEnabled() == null || options.getMqEnabled().booleanValue();
        String topic = StringUtils.hasText(options.getTopic()) ? options.getTopic().trim() : MESSAGE_DESTINATION.getTopic();
        String tag = StringUtils.hasText(options.getTag()) ? options.getTag().trim() : MESSAGE_DESTINATION.getTag();
        return new RocketMqSendConfig(enabled, topic, tag);
    }
}
