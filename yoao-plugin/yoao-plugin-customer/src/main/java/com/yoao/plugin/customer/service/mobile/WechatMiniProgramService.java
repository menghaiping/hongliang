package com.yoao.plugin.customer.service.mobile;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.pay.service.session.SessionTokenService;
import com.yoao.plugin.customer.config.WechatMiniProgramProperties;
import com.yoao.plugin.customer.vo.mobile.WechatPhoneInfoView;
import com.yoao.plugin.customer.vo.mobile.WechatSessionView;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.token.TokenService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

@Service
public class WechatMiniProgramService implements SessionTokenService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private WechatMiniProgramProperties properties;

    @Autowired
    private ObjectMapper objectMapper;

    public WechatSessionView code2Session(String code) {
        validateConfig();
        try {
            String url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + properties.getAppId()
                    + "&secret=" + properties.getAppSecret()
                    + "&js_code=" + code + "&grant_type=authorization_code";
            String body = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(body == null ? "{}" : body);
            assertWechatSuccess(root);
            WechatSessionView session = new WechatSessionView();
            session.setOpenid(root.path("openid").asText(null));
            session.setUnionId(root.path("unionid").asText(null));
            session.setSessionKey(root.path("session_key").asText(null));
            return session;
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BizException("error.plugin.customer.wechat-code2session-failed");
        }
    }

    public WechatPhoneInfoView getPhoneNumber(String phoneCode) {
        validateConfig();
        try {
            String accessToken = getAccessToken();
            String url = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=" + accessToken;
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, String> payload = new LinkedHashMap<String, String>();
            payload.put("code", phoneCode);
            String body = restTemplate.postForObject(url, new HttpEntity<String>(objectMapper.writeValueAsString(payload), headers), String.class);
            JsonNode root = objectMapper.readTree(body == null ? "{}" : body);
            assertWechatSuccess(root);
            JsonNode phoneInfo = root.path("phone_info");
            WechatPhoneInfoView view = new WechatPhoneInfoView();
            view.setPhoneNumber(phoneInfo.path("phoneNumber").asText(null));
            view.setPurePhoneNumber(phoneInfo.path("purePhoneNumber").asText(null));
            view.setCountryCode(phoneInfo.path("countryCode").asText(null));
            return view;
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BizException("error.plugin.customer.wechat-phone-authorize-failed");
        }
    }

    public WechatPhoneInfoView decryptPhoneNumber(String sessionKey, String encryptedData, String iv) {
        validateAppId();
        try {
            byte[] sessionKeyBytes = Base64.getDecoder().decode(requireText(sessionKey, "error.plugin.customer.wechat-session-key-expired"));
            byte[] encryptedDataBytes = Base64.getDecoder().decode(requireText(encryptedData, "error.plugin.customer.wechat-phone-decrypt-failed"));
            byte[] ivBytes = Base64.getDecoder().decode(requireText(iv, "error.plugin.customer.wechat-phone-decrypt-failed"));
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(sessionKeyBytes, "AES"), new IvParameterSpec(ivBytes));
            String json = new String(cipher.doFinal(encryptedDataBytes), StandardCharsets.UTF_8);
            JsonNode root = objectMapper.readTree(json);
            String appId = root.path("watermark").path("appid").asText(null);
            if (!properties.getAppId().equals(appId)) {
                throw new BizException("error.plugin.customer.wechat-phone-decrypt-failed");
            }
            WechatPhoneInfoView view = new WechatPhoneInfoView();
            view.setPhoneNumber(root.path("phoneNumber").asText(null));
            view.setPurePhoneNumber(root.path("purePhoneNumber").asText(null));
            view.setCountryCode(root.path("countryCode").asText(null));
            return view;
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BizException("error.plugin.customer.wechat-phone-decrypt-failed");
        }
    }

    private String getAccessToken() throws Exception {
        String url = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=" + properties.getAppId()
                + "&secret=" + properties.getAppSecret();
        String body = restTemplate.getForObject(url, String.class);
        JsonNode root = objectMapper.readTree(body == null ? "{}" : body);
        assertWechatSuccess(root);
        String accessToken = root.path("access_token").asText(null);
        if (!StringUtils.hasText(accessToken)) {
            throw new BizException("error.plugin.customer.wechat-access-token-failed");
        }
        return accessToken;
    }

    private void validateConfig() {
        validateAppId();
        if (!StringUtils.hasText(properties.getAppSecret())) {
            throw new BizException("error.plugin.customer.wechat-config-incomplete");
        }
    }

    private void validateAppId() {
        if (!StringUtils.hasText(properties.getAppId())) {
            throw new BizException("error.plugin.customer.wechat-config-incomplete");
        }
    }

    private void assertWechatSuccess(JsonNode root) {
        int errCode = root.path("errcode").asInt(0);
        if (errCode != 0) {
            throw new BizException("error.plugin.customer.wechat-api-failed", root.path("errmsg").asText("unknown"));
        }
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BizException(message);
        }
        return value.trim();
    }

    @Override
    public String getSessionKey(String code) {
        WechatSessionView wechatSessionView = code2Session(code);
        if (Objects.nonNull(wechatSessionView)) {
            return wechatSessionView.getSessionKey();
        }
        return null;
    }

    @Override
    public String getWechatMiniAccessToken() {
        try {
            return getAccessToken();
        } catch (Exception e) {
            throw new BizException("获取微信token异常");
        }
    }


}
