package com.yoao.boot.mq;

public class RocketMqSendConfig {

    private final boolean enabled;

    private final String topic;

    private final String tag;

    public RocketMqSendConfig(boolean enabled, String topic, String tag) {
        this.enabled = enabled;
        this.topic = topic;
        this.tag = tag;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getTopic() {
        return topic;
    }

    public String getTag() {
        return tag;
    }
}
