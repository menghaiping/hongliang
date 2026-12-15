package com.yoao.boot.message.sender;

import com.yoao.boot.exception.BizException;
import com.yoao.boot.message.model.ChannelMessageSendRequest;
import com.yoao.boot.message.model.MessageChannel;
import com.yoao.boot.message.service.MessageRuntimeConfig;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 短信消息发送器。
 * 通道级业务配置统一从运行时热刷新配置读取，不再回退到配置文件。
 */
@Component
public class SmsMessageSender implements MessageSender {

    private static final Logger log = LoggerFactory.getLogger(SmsMessageSender.class);

    /**
     * 默认短信通道开关。
     */
    private static final boolean DEFAULT_SMS_ENABLED = true;

    /**
     * 默认短信服务商。
     * 该默认值与系统初始化配置保持一致，用于 Redis 尚未加载时的兜底。
     */
    private static final String DEFAULT_SMS_PROVIDER = "volcengine";

    /**
     * 消息运行时配置读取器。
     */
    private final MessageRuntimeConfig runtimeConfig;

    /**
     * 短信服务商发送器索引。
     */
    private final Map<String, SmsProviderSender> senderMap;

    public SmsMessageSender(MessageRuntimeConfig runtimeConfig,
                            List<SmsProviderSender> senders) {
        this.runtimeConfig = runtimeConfig;
        this.senderMap = new LinkedHashMap<String, SmsProviderSender>();
        for (SmsProviderSender sender : senders) {
            this.senderMap.put(sender.provider(), sender);
        }
        log.info("Loaded SMS providers: {}", this.senderMap.keySet());
    }

    @Override
    public MessageChannel channel() {
        return MessageChannel.SMS;
    }

    @Override
    public void send(ChannelMessageSendRequest request) {
        if (!resolveEnabled()) {
            throw new BizException("短信通道未开启");
        }
        String provider = resolveProvider(request);
        SmsProviderSender sender = senderMap.get(provider);
        if (sender == null) {
            throw new BizException("未找到对应的短信服务商：" + provider);
        }
        validateRequest(request);
        sender.send(request);
    }

    /**
     * 解析短信通道开关。
     */
    private boolean resolveEnabled() {
        Boolean enabled = runtimeConfig.getBoolean("app.message.sms.enabled");
        return enabled != null ? enabled.booleanValue() : DEFAULT_SMS_ENABLED;
    }

    /**
     * 解析短信服务商。
     */
    private String resolveProvider(ChannelMessageSendRequest request) {
        String provider = firstNonBlank(
            request.getProvider(),
            runtimeConfig.getString("app.message.sms.provider"),
            DEFAULT_SMS_PROVIDER
        );
        if (!StringUtils.hasText(provider)) {
            throw new BizException("短信服务商不能为空");
        }
        return provider.trim().toLowerCase();
    }

    /**
     * 校验短信发送请求。
     */
    private void validateRequest(ChannelMessageSendRequest request) {
        requireText(request.getRecipient(), "短信接收手机号不能为空");
        requireText(request.getSignName(), "短信签名不能为空");
        requireText(request.getTemplateCode(), "短信模板编码不能为空");
    }

    /**
     * 校验并返回非空字符串。
     */
    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BizException(message);
        }
        return value.trim();
    }

    /**
     * 返回第一个非空字符串。
     */
    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }
}
