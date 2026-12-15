package com.yoao.boot.message.service;

import com.yoao.boot.exception.BizException;
import com.yoao.boot.message.dispatch.MessageDispatchGateway;
import com.yoao.boot.message.dispatch.MessageDispatchOptions;
import com.yoao.boot.message.model.ChannelMessageSendRequest;
import com.yoao.boot.message.model.MessageChannel;
import com.yoao.boot.message.model.MessageChannelRequest;
import com.yoao.boot.message.model.MessageSendRequest;
import com.yoao.boot.message.sender.MessageSender;
import com.yoao.boot.mq.RocketMqSendConfig;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 统一消息发送客户端。
 * 模块级开关优先读取运行时热刷新配置，缺失时使用代码默认值。
 */
@Component
public class MessageClient {

    /**
     * 消息模块默认启用状态。
     */
    private static final boolean DEFAULT_MESSAGE_ENABLED = true;

    private static final Logger log = LoggerFactory.getLogger(MessageClient.class);

    /**
     * 消息运行时配置读取器。
     */
    private final MessageRuntimeConfig runtimeConfig;

    /**
     * 模板解析器。
     */
    private final MessageTemplateResolver messageTemplateResolver;

    /**
     * 分发网关。
     */
    private final MessageDispatchGateway messageDispatchGateway;

    /**
     * 各渠道发送器索引。
     */
    private final Map<MessageChannel, MessageSender> senderMap;

    public MessageClient(MessageRuntimeConfig runtimeConfig,
                         MessageTemplateResolver messageTemplateResolver,
                         MessageDispatchGateway messageDispatchGateway,
                         List<MessageSender> senders) {
        this.runtimeConfig = runtimeConfig;
        this.messageTemplateResolver = messageTemplateResolver;
        this.messageDispatchGateway = messageDispatchGateway;
        this.senderMap = new LinkedHashMap<MessageChannel, MessageSender>();
        for (MessageSender sender : senders) {
            this.senderMap.put(sender.channel(), sender);
        }
    }

    /**
     * 发送统一消息请求。
     */
    public void send(MessageSendRequest request) {
        send(request, (MessageDispatchOptions) null);
    }

    /**
     * 按指定投递选项发送统一消息请求。
     */
    public void send(MessageSendRequest request, MessageDispatchOptions options) {
        if (!isEnabled(request == null ? null : request.getTemplateKey())) {
            return;
        }
        validateRequest(request);
        for (MessageChannelRequest channelRequest : request.getChannels()) {
            ChannelMessageSendRequest resolved = messageTemplateResolver.resolve(request, channelRequest);
            dispatchChannel(resolved, options);
        }
    }

    /**
     * 按 RocketMQ 配置发送统一消息请求。
     */
    public void send(MessageSendRequest request, RocketMqSendConfig config) {
        if (!isEnabled(request == null ? null : request.getTemplateKey())) {
            return;
        }
        validateRequest(request);
        for (MessageChannelRequest channelRequest : request.getChannels()) {
            ChannelMessageSendRequest resolved = messageTemplateResolver.resolve(request, channelRequest);
            dispatchChannel(resolved, config);
        }
    }

    /**
     * 直接发送单个渠道消息。
     */
    public void sendChannel(ChannelMessageSendRequest request) {
        if (!isEnabled(request == null ? null : request.getTemplateKey())) {
            return;
        }
        dispatchChannel(request, (MessageDispatchOptions) null);
    }

    /**
     * 按指定投递选项发送单个渠道消息。
     */
    public void sendChannel(ChannelMessageSendRequest request, MessageDispatchOptions options) {
        if (!isEnabled(request == null ? null : request.getTemplateKey())) {
            return;
        }
        dispatchChannel(request, options);
    }

    /**
     * 按 RocketMQ 配置发送单个渠道消息。
     */
    public void sendChannel(ChannelMessageSendRequest request, RocketMqSendConfig config) {
        if (!isEnabled(request == null ? null : request.getTemplateKey())) {
            return;
        }
        dispatchChannel(request, config);
    }

    /**
     * 分发渠道消息。
     */
    private void dispatchChannel(ChannelMessageSendRequest request, MessageDispatchOptions options) {
        MessageSender sender = resolveSender(request);
        if (options == null) {
            messageDispatchGateway.dispatch(request.getChannel(), request, sender);
            return;
        }
        messageDispatchGateway.dispatch(request.getChannel(), request, sender, options);
    }

    /**
     * 按 RocketMQ 配置分发渠道消息。
     */
    private void dispatchChannel(ChannelMessageSendRequest request, RocketMqSendConfig config) {
        MessageSender sender = resolveSender(request);
        if (config == null) {
            messageDispatchGateway.dispatch(request.getChannel(), request, sender);
            return;
        }
        messageDispatchGateway.dispatch(request.getChannel(), request, sender, config);
    }

    /**
     * 解析渠道发送器。
     */
    private MessageSender resolveSender(ChannelMessageSendRequest request) {
        if (request == null) {
            throw new BizException("渠道消息发送请求不能为空");
        }
        if (request.getChannel() == null) {
            throw new BizException("消息渠道不能为空");
        }
        MessageSender sender = senderMap.get(request.getChannel());
        if (sender == null) {
            throw new BizException("未找到对应的消息发送器：" + request.getChannel().getCode());
        }
        return sender;
    }

    /**
     * 校验统一消息请求。
     */
    private void validateRequest(MessageSendRequest request) {
        if (request == null) {
            throw new BizException("消息发送请求不能为空");
        }
        if (request.getChannels() == null || request.getChannels().isEmpty()) {
            throw new BizException("消息发送渠道不能为空");
        }
    }

    /**
     * 判断消息模块是否启用。
     * 开关属于业务配置，只从运行时配置读取，缺失时回退到代码默认值。
     */
    private boolean isEnabled(String templateKey) {
        Boolean enabled = runtimeConfig.getBoolean("app.message.enabled");
        if (enabled == null) {
            enabled = Boolean.valueOf(DEFAULT_MESSAGE_ENABLED);
        }
        if (enabled.booleanValue()) {
            return true;
        }
        log.info("消息功能已关闭，忽略本次发送请求，templateKey={}", templateKey);
        return false;
    }
}