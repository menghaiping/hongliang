package com.yoao.boot.message.sender;

import com.volcengine.model.request.SmsSendRequest;
import com.volcengine.model.response.SmsSendResponse;
import com.volcengine.service.sms.SmsService;
import com.volcengine.service.sms.SmsServiceInfo;
import com.volcengine.service.sms.SmsServiceInfoConfig;
import com.volcengine.service.sms.impl.SmsServiceImpl;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.message.model.ChannelMessageSendRequest;
import com.yoao.boot.message.service.MessageRuntimeConfig;
import java.net.URI;
import java.util.Map;
import org.springframework.util.StringUtils;

/**
 * 火山短信发送器。
 * 运行时配置优先从 Redis 热刷新读取，基础默认值使用代码常量兜底。
 */
public class VolcengineSmsProviderSender implements SmsProviderSender {

    private static final String DEFAULT_REGION = "cn-north-1";

    private static final String DEFAULT_SCHEME = "https";

    private static final String DEFAULT_HOST = "sms.volcengineapi.com";

    private final MessageRuntimeConfig runtimeConfig;

    public VolcengineSmsProviderSender(MessageRuntimeConfig runtimeConfig) {
        this.runtimeConfig = runtimeConfig;
    }

    @Override
    public String provider() {
        return "volcengine";
    }

    @Override
    public void send(ChannelMessageSendRequest request) {
        ResolvedVolcengineConfig volcengine = resolveConfig(request);
        validateConfig(volcengine, request);
        SmsSendRequest smsSendRequest = buildRequest(volcengine, request);
        try {
            SmsSendResponse response = createSmsService(volcengine).sendV2(smsSendRequest);
            assertVolcengineSuccess(response);
        } catch (Exception ex) {
            throw new BizException("Volcengine SMS send failed: " + ex.getMessage());
        }
    }

    private SmsSendRequest buildRequest(ResolvedVolcengineConfig volcengine, ChannelMessageSendRequest request) {
        SmsSendRequest smsSendRequest = new SmsSendRequest();
        smsSendRequest.setPhoneNumbers(request.getRecipient());
        smsSendRequest.setSmsAccount(volcengine.smsAccount);
        smsSendRequest.setSign(request.getSignName());
        smsSendRequest.setTemplateId(firstNonBlank(request.getTemplateId(), request.getTemplateCode()));
        if (request.getParams() != null && !request.getParams().isEmpty()) {
            smsSendRequest.setTemplateParamByMap(request.getParams());
        }
        String tag = attribute(request.getAttributes(), "tag");
        if (StringUtils.hasText(tag)) {
            smsSendRequest.setTag(tag);
        }
        String userExtCode = firstNonBlank(
            attribute(request.getAttributes(), "userExtCode"),
            attribute(request.getAttributes(), "user-ext-code")
        );
        if (StringUtils.hasText(userExtCode)) {
            smsSendRequest.setUserExtCode(userExtCode);
        }
        return smsSendRequest;
    }

    private SmsService createSmsService(ResolvedVolcengineConfig volcengine) throws Exception {
        SmsServiceInfoConfig config = new SmsServiceInfoConfig(volcengine.accessKey, volcengine.secretKey)
            .setRegion(volcengine.region)
            .setScheme(volcengine.scheme)
            .setHost(volcengine.host);
        return SmsServiceImpl.newSmsService(new SmsServiceInfo(config).GetServiceInfo());
    }

    private ResolvedVolcengineConfig resolveConfig(ChannelMessageSendRequest request) {
        String endpoint = firstNonBlank(
            runtimeConfig.getString("app.message.sms.volcengine.endpoint"),
            runtimeConfig.getString("app.message.sms.volcengine.host")
        );
        ResolvedEndpoint resolvedEndpoint = resolveEndpoint(endpoint);
        return new ResolvedVolcengineConfig(
            runtimeConfig.getString("app.message.sms.volcengine.access-key", "app.message.sms.volcengine.accessKey"),
            runtimeConfig.getString("app.message.sms.volcengine.secret-key", "app.message.sms.volcengine.secretKey"),
            firstNonBlank(
                attribute(request.getAttributes(), "smsAccount"),
                attribute(request.getAttributes(), "sms-account"),
                runtimeConfig.getString("app.message.sms.volcengine.sms-account", "app.message.sms.volcengine.smsAccount")
            ),
            firstNonBlank(runtimeConfig.getString("app.message.sms.volcengine.region"), DEFAULT_REGION),
            resolvedEndpoint.scheme,
            resolvedEndpoint.host
        );
    }

    private ResolvedEndpoint resolveEndpoint(String endpoint) {
        if (!StringUtils.hasText(endpoint)) {
            return new ResolvedEndpoint(DEFAULT_SCHEME, DEFAULT_HOST);
        }
        String candidate = endpoint.trim();
        if (!candidate.contains("://")) {
            return new ResolvedEndpoint(DEFAULT_SCHEME, candidate);
        }
        URI uri = URI.create(candidate);
        return new ResolvedEndpoint(
            firstNonBlank(uri.getScheme(), DEFAULT_SCHEME),
            firstNonBlank(uri.getHost(), DEFAULT_HOST)
        );
    }

    private void validateConfig(ResolvedVolcengineConfig volcengine, ChannelMessageSendRequest request) {
        if (!StringUtils.hasText(volcengine.accessKey)
            || !StringUtils.hasText(volcengine.secretKey)
            || !StringUtils.hasText(volcengine.smsAccount)
            || !StringUtils.hasText(volcengine.region)
            || !StringUtils.hasText(volcengine.scheme)
            || !StringUtils.hasText(volcengine.host)) {
            throw new BizException("Volcengine SMS config is incomplete");
        }
        if (!StringUtils.hasText(request.getRecipient())
            || !StringUtils.hasText(request.getSignName())
            || !StringUtils.hasText(firstNonBlank(request.getTemplateId(), request.getTemplateCode()))) {
            throw new BizException("Volcengine SMS request is incomplete");
        }
    }

    private void assertVolcengineSuccess(SmsSendResponse response) {
        if (response == null) {
            throw new BizException("Volcengine SMS send failed: empty response");
        }
        String code = response.getCode();
        if (StringUtils.hasText(code)
            && !"OK".equalsIgnoreCase(code)
            && !"SUCCESS".equalsIgnoreCase(code)
            && !"0".equals(code)) {
            throw new BizException("Volcengine SMS send failed: " + firstNonBlank(response.getMessage(), code));
        }
        if (response.getResponseMetadata() != null && response.getResponseMetadata().getError() != null) {
            throw new BizException(
                "Volcengine SMS send failed: " + firstNonBlank(
                    response.getResponseMetadata().getError().getMessage(),
                    response.getResponseMetadata().getError().getCode(),
                    "unknown error"
                )
            );
        }
    }

    private String attribute(Map<String, String> attributes, String key) {
        return attributes == null ? null : attributes.get(key);
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private static class ResolvedEndpoint {

        private final String scheme;

        private final String host;

        private ResolvedEndpoint(String scheme, String host) {
            this.scheme = scheme;
            this.host = host;
        }
    }

    private static class ResolvedVolcengineConfig {

        private final String accessKey;

        private final String secretKey;

        private final String smsAccount;

        private final String region;

        private final String scheme;

        private final String host;

        private ResolvedVolcengineConfig(String accessKey,
                                         String secretKey,
                                         String smsAccount,
                                         String region,
                                         String scheme,
                                         String host) {
            this.accessKey = accessKey;
            this.secretKey = secretKey;
            this.smsAccount = smsAccount;
            this.region = region;
            this.scheme = scheme;
            this.host = host;
        }
    }
}