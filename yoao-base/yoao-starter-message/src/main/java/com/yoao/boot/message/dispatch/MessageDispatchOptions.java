package com.yoao.boot.message.dispatch;

/**
 * 消息投递选项。
 */
public class MessageDispatchOptions {

    /**
     * 投递主题。
     */
    private final String topic;

    /**
     * 投递标签。
     */
    private final String tag;

    /**
     * 是否启用 MQ 投递。
     */
    private final Boolean mqEnabled;

    /**
     * 构造方法。
     */
    public MessageDispatchOptions(String topic, String tag) {
        this(topic, tag, null);
    }

    /**
     * 构造方法。
     */
    public MessageDispatchOptions(String topic, String tag, Boolean mqEnabled) {
        this.topic = topic;
        this.tag = tag;
        this.mqEnabled = mqEnabled;
    }

    /**
     * 创建投递选项构建器。
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 返回主题。
     */
    public String getTopic() {
        return topic;
    }

    /**
     * 返回标签。
     */
    public String getTag() {
        return tag;
    }

    /**
     * 返回 MQ 开关。
     */
    public Boolean getMqEnabled() {
        return mqEnabled;
    }

    /**
     * 消息投递选项构建器。
     */
    public static class Builder {

        /**
         * 投递主题。
         */
        private String topic;

        /**
         * 投递标签。
         */
        private String tag;

        /**
         * 是否启用 MQ 投递。
         */
        private Boolean mqEnabled;

        /**
         * 设置主题。
         */
        public Builder topic(String topic) {
            this.topic = topic;
            return this;
        }

        /**
         * 设置标签。
         */
        public Builder tag(String tag) {
            this.tag = tag;
            return this;
        }

        /**
         * 设置 MQ 开关。
         */
        public Builder mqEnabled(Boolean mqEnabled) {
            this.mqEnabled = mqEnabled;
            return this;
        }

        /**
         * 构建投递选项实例。
         */
        public MessageDispatchOptions build() {
            return new MessageDispatchOptions(topic, tag, mqEnabled);
        }
    }
}
