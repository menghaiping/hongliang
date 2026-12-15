package com.yoao.boot.message.consumer;

import com.alibaba.fastjson.JSON;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.message.model.MessageChannel;
import com.yoao.boot.message.model.MessageQueueMessage;
import com.yoao.boot.message.sender.MessageSender;
import com.yoao.boot.mq.MessagePayload;
import com.yoao.boot.mq.MessagePublisher;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

/**
 * 统一消息队列消费者。
 */
@Component
@ConditionalOnBean(MessagePublisher.class)
@RocketMQMessageListener(
    topic = "yoao-system-topic",
    consumerGroup = "yoao-message-consumer",
    selectorExpression = "message"
)
public class MessageQueueConsumer implements RocketMQListener<MessagePayload<MessageQueueMessage>> {

    /**
     * 日志记录器。
     */
    private static final Logger log = LoggerFactory.getLogger(MessageQueueConsumer.class);

    /**
     * 发送器映射表。
     */
    private final Map<MessageChannel, MessageSender> senderMap;

    /**
     * 构造方法。
     */
    public MessageQueueConsumer(List<MessageSender> senders) {
        this.senderMap = new LinkedHashMap<MessageChannel, MessageSender>();
        for (MessageSender sender : senders) {
            this.senderMap.put(sender.channel(), sender);
        }
    }

    /**
     * 消费队列消息。
     */
    @Override
    public void onMessage(MessagePayload<MessageQueueMessage> messagePayload) {
        if (messagePayload == null || messagePayload.getBody() == null) {
            log.warn("消息队列载荷为空，已忽略本次消费");
            return;
        }
        MessageQueueMessage message = messagePayload.getBody();
        log.info("消费消息队列消息：{}", JSON.toJSONString(message));
        MessageChannel channel = MessageChannel.fromCode(message.getChannel());
        if (channel == null) {
            throw new BizException("消息渠道编码不能为空：" + message.getChannel());
        }
        MessageSender sender = senderMap.get(channel);
        if (sender == null) {
            throw new BizException("未找到对应的消息发送器：" + channel.getCode());
        }
        sender.send(message.getRequest());
    }
}
