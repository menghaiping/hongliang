package com.yoao.boot.message.model;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 单渠道发送请求。
 */
@Data
@NoArgsConstructor
public class ChannelMessageSendRequest implements Serializable {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 消息渠道。
     */
    private MessageChannel channel;

    /**
     * 模板标识。
     */
    private String templateKey;

    /**
     * 接收人标识。
     */
    private String recipient;

    /**
     * 字段：provider。
     */
    private String provider;

    /**
     * 模板参数。
     */
    private Map<String, String> params = new LinkedHashMap<String, String>();

    /**
     * 模板数据。
     */
    private Map<String, String> data = new LinkedHashMap<String, String>();

    /**
     * 字段：signName。
     */
    private String signName;

    /**
     * 字段：templateCode。
     */
    private String templateCode;

    /**
     * 字段：templateId。
     */
    private String templateId;

    /**
     * 消息内容。
     */
    private String content;

    /**
     * 字段：contentParamName。
     */
    private String contentParamName;

    /**
     * 邮件主题。
     */
    private String subject;

    /**
     * 字段：html。
     */
    private Boolean html;

    /**
     * 字段：from。
     */
    private String from;

    /**
     * 字段：replyTo。
     */
    private String replyTo;

    /**
     * 字段：url。
     */
    private String url;

    /**
     * 字段：page。
     */
    private String page;

    /**
     * 字段：miniProgramAppId。
     */
    private String miniProgramAppId;

    /**
     * 字段：miniProgramPagePath。
     */
    private String miniProgramPagePath;

    /**
     * 字段：miniprogramState。
     */
    private String miniprogramState;

    /**
     * 字段：lang。
     */
    private String lang;

    /**
     * 扩展属性。
     */
    private Map<String, String> attributes = new LinkedHashMap<String, String>();
}
