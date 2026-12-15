package com.yoao.boot.message.sender;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.message.model.ChannelMessageSendRequest;
import com.yoao.boot.message.model.MessageChannel;
import com.yoao.boot.message.service.MessageRuntimeConfig;
import java.util.LinkedHashMap;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

/**
 * 微信小程序消息发送器。
 * 通道业务配置统一从运行时热刷新配置读取，不再回退到配置文件。
 */
@Component
@Slf4j
public class WechatMiniProgramMessageSender extends AbstractWechatMessageSender implements MessageSender {

    /**
     * 默认微信小程序通道开关。
     */
    private static final boolean DEFAULT_CHANNEL_ENABLED = true;

    /**
     * 默认 Token 地址模板。
     */
    private static final String DEFAULT_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s";

    /**
     * 默认发送地址模板。
     */
    private static final String DEFAULT_SEND_URL = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=%s";

    /**
     * 消息运行时配置读取器。
     */
    private final MessageRuntimeConfig runtimeConfig;

    public WechatMiniProgramMessageSender(MessageRuntimeConfig runtimeConfig,
                                          @Qualifier("messageRestTemplate") RestTemplate messageRestTemplate,
                                          ObjectMapper objectMapper) {
        super(messageRestTemplate, objectMapper);
        this.runtimeConfig = runtimeConfig;
    }

    @Override
    public MessageChannel channel() {
        return MessageChannel.WECHAT_MINI_PROGRAM;
    }

    @Override
    public void send(ChannelMessageSendRequest request) {
        if (!resolveEnabled()) {
            throw new BizException("微信小程序通道未开启");
        }
        String appId = requireText(resolveAppId(), "微信小程序 appId 不能为空");
        String appSecret = requireText(resolveAppSecret(), "微信小程序 appSecret 不能为空");
        String tokenUrl = requireText(resolveTokenUrl(), "微信小程序 tokenUrl 不能为空");
        String sendUrl = requireText(resolveSendUrl(), "微信小程序 sendUrl 不能为空");
        String miniProgramState = resolveMiniProgramState();
        String accessToken = getAccessToken(appId, appSecret, tokenUrl);
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("touser", requireText(request.getRecipient(), "微信小程序接收人 openId 不能为空"));
        payload.put("template_id", requireText(request.getTemplateId(), "微信小程序模板 ID 不能为空"));
        if (StringUtils.hasText(request.getPage())) {
            payload.put("page", request.getPage().trim());
        }
        payload.put("miniprogram_state", firstNonBlank(miniProgramState,request.getMiniprogramState(), "formal"));
        payload.put("lang", firstNonBlank(request.getLang(), "zh_CN"));
        payload.put("data", wrapTemplateData(request.getData()));
        log.info("微信小程序发送请求：{}", JSON.toJSONString(payload));
        String body = postJson(String.format(sendUrl, accessToken), payload);
        log.info("微信小程序发送结果：{}", JSON.toJSONString(body));
        assertWechatSuccess(body);
    }

    /**
     * 解析通道开关。
     */
    private boolean resolveEnabled() {
        Boolean enabled = runtimeConfig.getBoolean("app.message.wechat-mini-program.enabled");
        return enabled != null ? enabled.booleanValue() : DEFAULT_CHANNEL_ENABLED;
    }

    /**
     * 解析微信小程序 AppId。
     */
    private String resolveAppId() {
        return runtimeConfig.getString("app.message.wechat-mini-program.app-id", "app.message.wechat-mini-program.appId");
    }

    /**
     * 解析微信小程序 AppSecret。
     */
    private String resolveAppSecret() {
        return runtimeConfig.getString("app.message.wechat-mini-program.app-secret", "app.message.wechat-mini-program.appSecret");
    }

    /**
     * 解析微信小程序 Token 地址。
     */
    private String resolveTokenUrl() {
        return firstNonBlank(
            runtimeConfig.getString("app.message.wechat-mini-program.token-url", "app.message.wechat-mini-program.tokenUrl"),
            DEFAULT_TOKEN_URL
        );
    }

    /**
     * 解析微信小程序发送地址。
     */
    private String resolveSendUrl() {
        return firstNonBlank(
            runtimeConfig.getString("app.message.wechat-mini-program.send-url", "app.message.wechat-mini-program.sendUrl"),
            DEFAULT_SEND_URL
        );
    }

    private String resolveMiniProgramState() {
        return runtimeConfig.getString("app.message.wechat-mini-program.state");
    }
}