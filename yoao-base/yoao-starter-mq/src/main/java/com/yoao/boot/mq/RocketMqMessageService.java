package com.yoao.boot.mq;

import com.yoao.boot.exception.BizException;
import java.time.LocalDateTime;
import java.util.UUID;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

/**
 * RocketMQ 消息发布服务。
 */
@Service
public class RocketMqMessageService implements MessagePublisher {

    /**
     * 日志对象。
     */
    private static final Logger log = LoggerFactory.getLogger(RocketMqMessageService.class);

    /**
     * RocketMQ 模板实例。
     */
    private final RocketMQTemplate rocketMQTemplate;

    /**
     * 构造 RocketMQ 消息发布服务。
     *
     * @param rocketMQTemplate RocketMQ 模板实例
     */
    public RocketMqMessageService(RocketMQTemplate rocketMQTemplate) {
        this.rocketMQTemplate = rocketMQTemplate;
    }

    /**
     * 按默认 RocketMQ 目的地同步发送消息。
     *
     * @param destination 消息目的地
     * @param eventType 事件类型
     * @param body 业务载荷
     * @param <T> 载荷类型
     */
    @Override
    public <T> void syncPublish(MessageDestination destination, String eventType, T body) {
        syncPublish(MessageDestinations.rocketMq(destination), eventType, body);
    }

    /**
     * 按发送配置同步发送消息。
     *
     * @param config RocketMQ 发送配置
     * @param eventType 事件类型
     * @param body 业务载荷
     * @param <T> 载荷类型
     */
    @Override
    public <T> void syncPublish(RocketMqSendConfig config, String eventType, T body) {
        syncPublish(config, eventType, body, 5000);
    }

    /**
     * 按发送配置和超时时间同步发送消息。
     *
     * @param config RocketMQ 发送配置
     * @param eventType 事件类型
     * @param body 业务载荷
     * @param timeoutMillis 同步发送超时时间（毫秒）
     * @param <T> 载荷类型
     */
    @Override
    public <T> void syncPublish(RocketMqSendConfig config, String eventType, T body, long timeoutMillis) {
        if (!isEnabled(config)) {
            log.debug("RocketMQ sync send skipped, eventType={}", eventType);
            return;
        }
        String destination = buildDestination(config);
        MessagePayload<T> payload = buildPayload(eventType, body);
        SendResult sendResult = rocketMQTemplate.syncSend(destination, payload, timeoutMillis);
        log.debug("RocketMQ sync send success, destination={}, eventType={}, traceId={}, status={}, msgId={}",
            destination,
            eventType,
            payload.getTraceId(),
            sendResult == null ? null : sendResult.getSendStatus(),
            sendResult == null ? null : sendResult.getMsgId());
    }

    /**
     * 按默认 RocketMQ 目的地异步发送消息。
     *
     * @param destination 消息目的地
     * @param eventType 事件类型
     * @param body 业务载荷
     * @param <T> 载荷类型
     */
    @Override
    public <T> void asyncPublish(MessageDestination destination, String eventType, T body) {
        asyncPublish(MessageDestinations.rocketMq(destination), eventType, body);
    }

    /**
     * 按发送配置异步发送消息。
     *
     * @param config RocketMQ 发送配置
     * @param eventType 事件类型
     * @param body 业务载荷
     * @param <T> 载荷类型
     */
    @Override
    public <T> void asyncPublish(RocketMqSendConfig config, String eventType, T body) {
        if (!isEnabled(config)) {
            log.debug("RocketMQ async send skipped, eventType={}", eventType);
            return;
        }
        String destination = buildDestination(config);
        MessagePayload<T> payload = buildPayload(eventType, body);
        rocketMQTemplate.asyncSend(destination, payload, new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
                log.debug("RocketMQ async send success, destination={}, eventType={}, traceId={}, status={}, msgId={}",
                    destination,
                    eventType,
                    payload.getTraceId(),
                    sendResult == null ? null : sendResult.getSendStatus(),
                    sendResult == null ? null : sendResult.getMsgId());
            }

            @Override
            public void onException(Throwable throwable) {
                log.warn("RocketMQ async send failed, destination={}, eventType={}, traceId={}",
                    destination,
                    eventType,
                    payload.getTraceId(),
                    throwable);
            }
        });
    }

    /**
     * 按默认 RocketMQ 目的地发送延时消息。
     *
     * @param destination 消息目的地
     * @param eventType 事件类型
     * @param body 业务载荷
     * @param delayLevel 延时级别
     */
    @Override
    public void delayPublish(MessageDestination destination, String eventType, Object body, int delayLevel) {
        delayPublish(MessageDestinations.rocketMq(destination), eventType, body, delayLevel);
    }

    /**
     * 按发送配置发送延时消息。
     *
     * @param config RocketMQ 发送配置
     * @param eventType 事件类型
     * @param body 业务载荷
     * @param delayLevel 延时级别
     */
    @Override
    public void delayPublish(RocketMqSendConfig config, String eventType, Object body, int delayLevel) {
        if (!isEnabled(config)) {
            log.debug("RocketMQ delay send skipped, eventType={}, delayLevel={}", eventType, delayLevel);
            return;
        }
        String destination = buildDestination(config);
        MessagePayload<Object> payload = buildPayload(eventType, body);
        SendResult sendResult = rocketMQTemplate.syncSend(
            destination,
            MessageBuilder.withPayload(payload).build(),
            5000,
            delayLevel
        );
        log.debug("RocketMQ delay send success, destination={}, eventType={}, traceId={}, delayLevel={}, status={}, msgId={}",
            destination,
            eventType,
            payload.getTraceId(),
            delayLevel,
            sendResult == null ? null : sendResult.getSendStatus(),
            sendResult == null ? null : sendResult.getMsgId());
    }

    /**
     * 兼容旧风格的同步发送入口。
     *
     * @param config RocketMQ 发送配置
     * @param eventType 事件类型
     * @param body 业务载荷
     * @param <T> 载荷类型
     */
    public <T> void syncSend(RocketMqSendConfig config, String eventType, T body) {
        syncPublish(config, eventType, body);
    }

    /**
     * 兼容旧风格的带超时同步发送入口。
     *
     * @param config RocketMQ 发送配置
     * @param eventType 事件类型
     * @param body 业务载荷
     * @param timeoutMillis 超时时间（毫秒）
     * @param <T> 载荷类型
     */
    public <T> void syncSend(RocketMqSendConfig config, String eventType, T body, long timeoutMillis) {
        syncPublish(config, eventType, body, timeoutMillis);
    }

    /**
     * 兼容旧风格的异步发送入口。
     *
     * @param config RocketMQ 发送配置
     * @param eventType 事件类型
     * @param body 业务载荷
     * @param <T> 载荷类型
     */
    public <T> void asyncSend(RocketMqSendConfig config, String eventType, T body) {
        asyncPublish(config, eventType, body);
    }

    /**
     * 兼容旧风格的延时发送入口。
     *
     * @param config RocketMQ 发送配置
     * @param eventType 事件类型
     * @param body 业务载荷
     * @param delayLevel 延时级别
     */
    public void sendDelay(RocketMqSendConfig config, String eventType, Object body, int delayLevel) {
        delayPublish(config, eventType, body, delayLevel);
    }

    /**
     * 构建统一消息载荷。
     *
     * @param eventType 事件类型
     * @param body 业务载荷
     * @param <T> 载荷类型
     * @return 统一消息载荷
     */
    private <T> MessagePayload<T> buildPayload(String eventType, T body) {
        return new MessagePayload<T>(eventType, body, LocalDateTime.now(), UUID.randomUUID().toString());
    }

    /**
     * 构建 RocketMQ 目的地地址。
     *
     * @param config RocketMQ 发送配置
     * @return MQ 目的地地址
     */
    private String buildDestination(RocketMqSendConfig config) {
        if (config == null) {
            throw new BizException("RocketMQ send config must not be null");
        }
        String topic = config.getTopic();
        if (topic == null || topic.trim().isEmpty()) {
            throw new BizException("RocketMQ topic must not be empty");
        }
        String tag = config.getTag();
        return (tag == null || tag.trim().isEmpty()) ? topic : topic + ":" + tag;
    }

    /**
     * 判断发送配置是否允许发送。
     *
     * @param config RocketMQ 发送配置
     * @return true 表示允许发送
     */
    private boolean isEnabled(RocketMqSendConfig config) {
        return config != null && config.isEnabled();
    }
}
