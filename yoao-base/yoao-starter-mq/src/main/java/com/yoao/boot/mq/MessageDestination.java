package com.yoao.boot.mq;

public class MessageDestination {

    private final String topic;

    private final String tag;

    public MessageDestination(String topic, String tag) {
        this.topic = topic;
        this.tag = tag;
    }

    public String getTopic() {
        return topic;
    }

    public String getTag() {
        return tag;
    }
}