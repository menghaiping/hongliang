package com.yoao.boot.message.sender;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.message.model.ChannelMessageSendRequest;
import com.yoao.boot.message.model.MessageChannel;
import com.yoao.boot.message.service.MessageRuntimeConfig;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

/**
 * 微信公众号消息发送器。
 * 通道业务配置统一从运行时热刷新配置读取，不再回退到配置文件。
 */
@Component
public class WechatOfficialAccountMessageSender extends AbstractWechatMessageSender implements MessageSender {

    /**
     * 默认微信公众号通道开关。
     */
    private static final boolean DEFAULT_CHANNEL_ENABLED = true;

    /**
     * 默认 Token 地址模板。
     */
    private static final String DEFAULT_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s";

    /**
     * 默认发送地址模板。
     */
    private static final String DEFAULT_SEND_URL = "https://api.weixin.qq.com/cgi-bin/message/template/send?access_token=%s";

    /**
     * 消息运行时配置读取器。
     */
    private final MessageRuntimeConfig runtimeConfig;

    public WechatOfficialAccountMessageSender(MessageRuntimeConfig runtimeConfig,
                                              @Qualifier("messageRestTemplate") RestTemplate messageRestTemplate,
                                              ObjectMapper objectMapper) {
        super(messageRestTemplate, objectMapper);
        this.runtimeConfig = runtimeConfig;
    }

    @Override
    public MessageChannel channel() {
        return MessageChannel.WECHAT_OFFICIAL_ACCOUNT;
    }

    @Override
    public void send(ChannelMessageSendRequest request) {
        if (!resolveEnabled()) {
            throw new BizException("微信公众号通道未开启");
        }
        String appId = requireText(resolveAppId(), "微信公众号 appId 不能为空");
        String appSecret = requireText(resolveAppSecret(), "微信公众号 appSecret 不能为空");
        String tokenUrl = requireText(resolveTokenUrl(), "微信公众号 tokenUrl 不能为空");
        String sendUrl = requireText(resolveSendUrl(), "微信公众号 sendUrl 不能为空");
        String accessToken = getAccessToken(appId, appSecret, tokenUrl);
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("touser", requireText(request.getRecipient(), "微信公众号接收人 openId 不能为空"));
        payload.put("template_id", requireText(request.getTemplateId(), "微信公众号模板 ID 不能为空"));
        if (StringUtils.hasText(request.getUrl())) {
            payload.put("url", request.getUrl().trim());
        }
        if (StringUtils.hasText(request.getMiniProgramAppId()) || StringUtils.hasText(request.getMiniProgramPagePath())) {
            Map<String, String> miniProgram = new LinkedHashMap<String, String>();
            miniProgram.put("appid", requireText(request.getMiniProgramAppId(), "跳转小程序 appId 不能为空"));
            miniProgram.put("pagepath", requireText(request.getMiniProgramPagePath(), "跳转小程序 pagePath 不能为空"));
            payload.put("miniprogram", miniProgram);
        }
        payload.put("data", wrapTemplateData(request.getData()));
        String body = postJson(String.format(sendUrl, accessToken), payload);
        assertWechatSuccess(body);
    }

    /**
     * 解析通道开关。
     */
    private boolean resolveEnabled() {
        Boolean enabled = runtimeConfig.getBoolean("app.message.wechat-official-account.enabled");
        return enabled != null ? enabled.booleanValue() : DEFAULT_CHANNEL_ENABLED;
    }

    /**
     * 解析微信公众号 AppId。
     */
    private String resolveAppId() {
        return runtimeConfig.getString("app.message.wechat-official-account.app-id", "app.message.wechat-official-account.appId");
    }

    /**
     * 解析微信公众号 AppSecret。
     */
    private String resolveAppSecret() {
        return runtimeConfig.getString("app.message.wechat-official-account.app-secret", "app.message.wechat-official-account.appSecret");
    }

    /**
     * 解析微信公众号 Token 地址。
     */
    private String resolveTokenUrl() {
        return firstNonBlank(
            runtimeConfig.getString("app.message.wechat-official-account.token-url", "app.message.wechat-official-account.tokenUrl"),
            DEFAULT_TOKEN_URL
        );
    }

    /**
     * 解析微信公众号发送地址。
     */
    private String resolveSendUrl() {
        return firstNonBlank(
            runtimeConfig.getString("app.message.wechat-official-account.send-url", "app.message.wechat-official-account.sendUrl"),
            DEFAULT_SEND_URL
        );
    }
}