package com.yoao.boot.message.sender;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoao.boot.exception.BizException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

/**
 * 微信渠道发送抽象基类。
 */
abstract class AbstractWechatMessageSender {

    /**
     * 缓存的 access_token。
     */
    private volatile String cachedAccessToken;

    /**
     * access_token 过期时间戳。
     */
    private volatile long cachedAccessTokenExpireAt;

    /**
     * HTTP 客户端。
     */
    protected final RestTemplate restTemplate;

    /**
     * JSON 处理器。
     */
    protected final ObjectMapper objectMapper;

    /**
     * 构造方法。
     */
    protected AbstractWechatMessageSender(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 获取 access_token。
     */
    protected synchronized String getAccessToken(String appId, String appSecret, String tokenUrlTemplate) {
        long now = System.currentTimeMillis();
        if (StringUtils.hasText(cachedAccessToken) && cachedAccessTokenExpireAt > now) {
            return cachedAccessToken;
        }
        try {
            String body = restTemplate.getForObject(String.format(tokenUrlTemplate, appId, appSecret), String.class);
            JsonNode root = objectMapper.readTree(body == null ? "{}" : body);
            assertWechatSuccess(root);
            String accessToken = root.path("access_token").asText(null);
            if (!StringUtils.hasText(accessToken)) {
                throw new BizException("获取微信 access_token 失败");
            }
            long expiresIn = root.path("expires_in").asLong(7200L);
            cachedAccessToken = accessToken;
            cachedAccessTokenExpireAt = now + Math.max(300L, expiresIn - 300L) * 1000L;
            return accessToken;
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BizException("获取微信 access_token 失败");
        }
    }

    /**
     * 发送 JSON POST 请求。
     */
    protected String postJson(String url, Map<String, Object> payload) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            return restTemplate.postForObject(
                url,
                new HttpEntity<String>(objectMapper.writeValueAsString(payload), headers),
                String.class
            );
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BizException("微信接口返回结果为空");
        }
    }

    /**
     * 包装模板数据。
     */
    protected Map<String, Object> wrapTemplateData(Map<String, String> data) {
        Map<String, Object> wrapped = new LinkedHashMap<String, Object>();
        if (data == null) {
            return wrapped;
        }
        for (Map.Entry<String, String> entry : data.entrySet()) {
            if (!StringUtils.hasText(entry.getKey())) {
                continue;
            }
            Map<String, String> value = new LinkedHashMap<String, String>();
            value.put("value", entry.getValue());
            wrapped.put(entry.getKey(), value);
        }
        return wrapped;
    }

    /**
     * 校验微信调用结果。
     */
    protected void assertWechatSuccess(String body) {
        try {
            JsonNode root = objectMapper.readTree(body == null ? "{}" : body);
            assertWechatSuccess(root);
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BizException("微信接口返回结果为空");
        }
    }

    /**
     * 校验微信调用结果。
     */
    protected void assertWechatSuccess(JsonNode root) {
        int errCode = root.path("errcode").asInt(0);
        if (errCode != 0) {
            throw new BizException("微信接口调用失败：" + root.path("errmsg").asText("未知错误"));
        }
    }

    /**
     * 校验字符串。
     */
    protected String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BizException(message);
        }
        return value.trim();
    }

    /**
     * 获取第一个非空字符串。
     */
    protected String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }
}
