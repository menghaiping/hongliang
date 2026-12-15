package com.yoao.boot.mq;

public final class MessageDestinations {

    private MessageDestinations() {
    }

    public static RocketMqSendConfig rocketMq(MessageDestination destination) {
        if (destination == null) {
            return null;
        }
        return new RocketMqSendConfig(true, destination.getTopic(), destination.getTag());
    }
}