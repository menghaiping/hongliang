package com.yoao.boot.message.sender;

import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsRequest;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsResponse;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.message.model.ChannelMessageSendRequest;
import com.yoao.boot.message.service.MessageRuntimeConfig;
import org.springframework.util.StringUtils;

/**
 * 阿里云短信发送器。
 * 运行时配置优先从 Redis 热刷新读取，基础默认值使用代码常量兜底。
 */
public class AliyunSmsProviderSender implements SmsProviderSender {

    /**
     * 默认阿里云地域。
     */
    private static final String DEFAULT_REGION_ID = "cn-hangzhou";

    /**
     * 默认阿里云短信接入域名。
     */
    private static final String DEFAULT_ENDPOINT = "dysmsapi.aliyuncs.com";

    /**
     * JSON 序列化器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 消息运行时配置读取器。
     */
    private final MessageRuntimeConfig runtimeConfig;

    public AliyunSmsProviderSender(ObjectMapper objectMapper,
                                   MessageRuntimeConfig runtimeConfig) {
        this.objectMapper = objectMapper;
        this.runtimeConfig = runtimeConfig;
    }

    @Override
    public String provider() {
        return "aliyun";
    }

    @Override
    public void send(ChannelMessageSendRequest request) {
        String accessKeyId = runtimeConfig.getString("app.message.sms.aliyun.access-key-id", "app.message.sms.aliyun.accessKeyId");
        String accessKeySecret = runtimeConfig.getString("app.message.sms.aliyun.access-key-secret", "app.message.sms.aliyun.accessKeySecret");
        String regionId = firstNonBlank(
            runtimeConfig.getString("app.message.sms.aliyun.region-id", "app.message.sms.aliyun.regionId"),
            DEFAULT_REGION_ID
        );
        String endpoint = firstNonBlank(
            runtimeConfig.getString("app.message.sms.aliyun.endpoint"),
            DEFAULT_ENDPOINT
        );
        if (!StringUtils.hasText(accessKeyId)
            || !StringUtils.hasText(accessKeySecret)
            || !StringUtils.hasText(regionId)
            || !StringUtils.hasText(endpoint)) {
            throw new BizException("阿里云短信配置不完整");
        }
        DefaultProfile profile = DefaultProfile.getProfile(regionId, accessKeyId, accessKeySecret);
        try {
            DefaultProfile.addEndpoint(regionId, "Dysmsapi", endpoint);
        } catch (Exception ex) {
            throw new BizException("阿里云短信 endpoint 配置失败：" + ex.getMessage());
        }
        IAcsClient client = new DefaultAcsClient(profile);
        SendSmsRequest sendSmsRequest = new SendSmsRequest();
        sendSmsRequest.setSysMethod(MethodType.POST);
        sendSmsRequest.setPhoneNumbers(request.getRecipient());
        sendSmsRequest.setSignName(request.getSignName());
        sendSmsRequest.setTemplateCode(request.getTemplateCode());
        sendSmsRequest.setTemplateParam(writeTemplateParams(request));
        try {
            SendSmsResponse response = client.getAcsResponse(sendSmsRequest);
            if (response == null || !"OK".equalsIgnoreCase(response.getCode())) {
                String message = response == null ? "未知错误" : response.getMessage();
                throw new BizException("阿里云短信发送失败：" + message);
            }
        } catch (Exception ex) {
            throw new BizException("阿里云短信发送失败：" + ex.getMessage());
        }
    }

    /**
     * 序列化短信模板参数。
     */
    private String writeTemplateParams(ChannelMessageSendRequest request) {
        try {
            return objectMapper.writeValueAsString(request.getParams());
        } catch (JsonProcessingException ex) {
            throw new BizException("阿里云短信模板参数序列化失败");
        }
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