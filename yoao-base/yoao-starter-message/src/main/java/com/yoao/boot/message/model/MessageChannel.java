package com.yoao.boot.message.model;

import java.util.Locale;

/**
 * 消息渠道枚举。
 */
public enum MessageChannel {

    /**
     * 短信渠道。
     */
    SMS("sms"),

    /**
     * 构造方法。
     */
    WECHAT_OFFICIAL_ACCOUNT("wechat-official-account"),

    /**
     * 构造方法。
     */
    WECHAT_MINI_PROGRAM("wechat-mini-program"),

    /**
     * 邮箱渠道。
     */
    EMAIL("email");

    /**
     * 字段：code。
     */
    private final String code;

    /**
     * 构造方法。
     */
    MessageChannel(String code) {
        this.code = code;
    }

    /**
     * 返回渠道编码。
     */
    public String getCode() {
        return code;
    }

    /**
     * 根据编码解析渠道。
     */
    public static MessageChannel fromCode(String code) {
        if (code == null) {
            return null;
        }
        String normalized = code.trim().toLowerCase(Locale.ROOT).replace('_', '-');
        for (MessageChannel channel : values()) {
            if (channel.code.equals(normalized)) {
                return channel;
            }
        }
        return null;
    }
}
