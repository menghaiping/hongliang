package com.yoao.boot.auth.signature;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoao.boot.auth.TokenSessionService;
import com.yoao.boot.auth.annotation.AuthSystemResolver;
import com.yoao.boot.auth.annotation.AuthSystemRule;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.CachedBodyRequestFilter;
import com.yoao.boot.auth.mobile.MobileAuthInterceptor;
import com.yoao.boot.cache.RequestSecretCacheService;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.SignatureUtils;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.security.SecurityUtils;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

public class AuthSystemSignatureInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper;
    private final RequestSecretCacheService requestSecretCacheService;
    private final Environment environment;
    private final TokenSessionService tokenSessionService;

    public AuthSystemSignatureInterceptor(ObjectMapper objectMapper,
                                          RequestSecretCacheService requestSecretCacheService,
                                          Environment environment,
                                          TokenSessionService tokenSessionService) {
        this.objectMapper = objectMapper;
        this.requestSecretCacheService = requestSecretCacheService;
        this.environment = environment;
        this.tokenSessionService = tokenSessionService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
         if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        AuthSystemRule rule = AuthSystemResolver.resolveRule(handlerMethod, request, tokenSessionService);
        if (!rule.supports(AuthSystemType.ADMIN)
            || Boolean.TRUE.equals(request.getAttribute(MobileAuthInterceptor.MOBILE_AUTH_HANDLED_ATTRIBUTE))) {
            return true;
        }
        if (AuthSystemResolver.resolveTokenSystem(request, tokenSessionService) == AuthSystemType.MOBILE) {
            writeFail(response, HttpServletResponse.SC_UNAUTHORIZED, "需要后台管理端登录令牌");
            return false;
        }
        if (rule.isLogin()) {
            Authentication authentication = SecurityUtils.authentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                writeFail(response, HttpServletResponse.SC_UNAUTHORIZED, "请先登录");
                return false;
            }
        }
        if (!rule.isSign()) {
            return true;
        }
        Map<String, String> signParams = collectSignParams(request);
        String signature = signParams.remove("signature");
        String timestamp = signParams.remove("timestamp");
        if (!StringUtils.hasText(signature) || !StringUtils.hasText(timestamp)) {
            writeFail(response, HttpServletResponse.SC_BAD_REQUEST, "缺少签名参数");
            return false;
        }
        if (rule.isTimestamp() && !validateTimestamp(timestamp, rule.getMaxSkewSeconds())) {
            writeFail(response, HttpServletResponse.SC_BAD_REQUEST, "请求时间戳无效");
            return false;
        }
        String token = resolveToken(request);
        if (!StringUtils.hasText(token)) {
            writeFail(response, HttpServletResponse.SC_UNAUTHORIZED, "缺少登录令牌");
            return false;
        }
        String secretKey = requestSecretCacheService.getSecretKey(token);
        if (!StringUtils.hasText(secretKey)) {
            writeFail(response, HttpServletResponse.SC_UNAUTHORIZED, "签名密钥已过期，请重新登录");
            return false;
        }
        signParams.put("timestamp", timestamp);
        String expected = SignatureUtils.buildSignature(signParams, secretKey);
        if (!expected.equalsIgnoreCase(signature)) {
            writeFail(
                response,
                HttpServletResponse.SC_BAD_REQUEST,
                isNonProd() ? "签名校验失败，正确签名：" + expected : "签名校验失败"
            );
            return false;
        }
        return true;
    }

    private boolean validateTimestamp(String timestamp, long maxSkewSeconds) {
        try {
            long value = Long.parseLong(timestamp);
            long now = Instant.now().getEpochSecond();
            return Math.abs(now - value) <= maxSkewSeconds;
        } catch (Exception ex) {
            return false;
        }
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7).trim();
        }
        return null;
    }

    private Map<String, String> collectSignParams(HttpServletRequest request) throws Exception {
        Map<String, String> result = new LinkedHashMap<String, String>();
        Enumeration<String> parameterNames = request.getParameterNames();
        while (parameterNames.hasMoreElements()) {
            String name = parameterNames.nextElement();
            String value = request.getParameter(name);
            if (value != null) {
                result.put(name, value);
            }
        }
        if (request instanceof MultipartHttpServletRequest) {
            MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
            for (Map.Entry<String, String[]> entry : multipartRequest.getParameterMap().entrySet()) {
                String[] values = entry.getValue();
                if (values != null && values.length > 0 && values[0] != null) {
                    result.put(entry.getKey(), values[0]);
                }
            }
        }
        Object cachedBody = request.getAttribute(CachedBodyRequestFilter.CACHED_BODY_ATTRIBUTE);
        String body = cachedBody instanceof String ? (String) cachedBody : null;
        if (StringUtils.hasText(body) && body.trim().startsWith("{")) {
            Map<String, Object> bodyMap = objectMapper.readValue(body, new TypeReference<Map<String, Object>>() {
            });
            result.putAll(SignatureUtils.flattenMap(bodyMap == null ? Collections.<String, Object>emptyMap() : bodyMap));
        }
        return result;
    }

    private boolean isNonProd() {
        List<String> activeProfiles = Arrays.asList(environment.getActiveProfiles());
        return !activeProfiles.isEmpty() && !activeProfiles.contains(GlobalConstant.Env.PROD);
    }

    private void writeFail(HttpServletResponse response, int status, String message) throws Exception {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.fail(message)));
    }
}
