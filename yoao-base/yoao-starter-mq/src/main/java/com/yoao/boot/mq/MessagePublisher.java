package com.yoao.boot.mq;

public interface MessagePublisher {

    <T> void syncPublish(MessageDestination destination, String eventType, T body);

    <T> void syncPublish(RocketMqSendConfig config, String eventType, T body);

    <T> void syncPublish(RocketMqSendConfig config, String eventType, T body, long timeoutMillis);

    <T> void asyncPublish(MessageDestination destination, String eventType, T body);

    <T> void asyncPublish(RocketMqSendConfig config, String eventType, T body);

    void delayPublish(MessageDestination destination, String eventType, Object body, int delayLevel);

    void delayPublish(RocketMqSendConfig config, String eventType, Object body, int delayLevel);
}