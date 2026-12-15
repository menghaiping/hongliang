package com.yoao.boot.message.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一消息发送请求。
 */
@Data
@NoArgsConstructor
public class MessageSendRequest implements Serializable {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 模板标识。
     */
    private String templateKey;

    /**
     * 模板参数。
     */
    private Map<String, String> params = new LinkedHashMap<String, String>();

    /**
     * 字段：channels。
     */
    private List<MessageChannelRequest> channels = new ArrayList<MessageChannelRequest>();

    /**
     * 构造方法。
     */
    public MessageSendRequest(String templateKey,
                              Map<String, String> params,
                              List<MessageChannelRequest> channels) {
        this.templateKey = templateKey;
        if (params != null) {
            this.params.putAll(params);
        }
        if (channels != null) {
            this.channels.addAll(channels);
        }
    }
}
