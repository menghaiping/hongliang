package com.yoao.boot.auth.mobile;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoao.boot.auth.TokenSession;
import com.yoao.boot.auth.TokenSessionService;
import com.yoao.boot.auth.annotation.AuthSystemResolver;
import com.yoao.boot.auth.annotation.AuthSystemRule;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.cache.RequestSecretCacheService;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.SignatureUtils;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.security.MobileAuthenticationToken;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.lang.Nullable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.HandlerInterceptor;

public class MobileAuthInterceptor implements HandlerInterceptor {

    public static final String MOBILE_AUTH_HANDLED_ATTRIBUTE = MobileAuthInterceptor.class.getName() + ".HANDLED";
    private static final String CACHED_BODY_ATTRIBUTE = "CACHED_REQUEST_BODY";

    private final MobileAppAuthProvider mobileAppAuthProvider;
    private final TokenSessionService tokenSessionService;
    private final ObjectMapper objectMapper;
    private final RequestSecretCacheService requestSecretCacheService;
    private final Environment environment;

    public MobileAuthInterceptor(@Nullable MobileAppAuthProvider mobileAppAuthProvider,
                                 TokenSessionService tokenSessionService,
                                 ObjectMapper objectMapper,
                                 RequestSecretCacheService requestSecretCacheService,
                                 Environment environment) {
        this.mobileAppAuthProvider = mobileAppAuthProvider;
        this.tokenSessionService = tokenSessionService;
        this.objectMapper = objectMapper;
        this.requestSecretCacheService = requestSecretCacheService;
        this.environment = environment;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        AuthSystemRule rule = AuthSystemResolver.resolveRule(handlerMethod, request, tokenSessionService);
        if (!rule.supports(AuthSystemType.MOBILE)) {
            return true;
        }
        boolean allowAdminFallback = rule.supports(AuthSystemType.ADMIN);
        try {
            MobileAppPrincipal principal = authenticateByRule(request, rule);
            if (StringUtils.hasText(rule.getCode()) && !principal.hasPermission(rule.getCode())) {
                writeFail(response, HttpServletResponse.SC_FORBIDDEN, "移动端权限不足");
                return false;
            }
            if (isAuthenticated(principal)) {
                SecurityContextHolder.getContext().setAuthentication(new MobileAuthenticationToken(principal));
            }
            request.setAttribute(MOBILE_AUTH_HANDLED_ATTRIBUTE, Boolean.TRUE);
            return true;
        } catch (Exception ex) {
            if (allowAdminFallback) {
                return true;
            }
            SecurityContextHolder.clearContext();
            writeFail(response, HttpServletResponse.SC_UNAUTHORIZED, resolveClientMessage(ex));
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        if (Boolean.TRUE.equals(request.getAttribute(MOBILE_AUTH_HANDLED_ATTRIBUTE))) {
            SecurityContextHolder.clearContext();
        }
    }

    private MobileAppPrincipal authenticateByRule(HttpServletRequest request, AuthSystemRule rule) throws Exception {
        if (!rule.isLogin() && !rule.isSign()) {
            return buildAnonymousPrincipal();
        }
        MobileAppPrincipal principal = rule.isLogin() ? authenticateByAnyMode(request, rule) : buildAnonymousPrincipal();
        if (rule.isSign()) {
            validateSignature(request, rule.isTimestamp(), rule.getMaxSkewSeconds());
        }
        return principal;
    }

    private MobileAppPrincipal authenticateByAnyMode(HttpServletRequest request, AuthSystemRule rule) {
        Set<MobileAuthMode> modes = new LinkedHashSet<MobileAuthMode>(Arrays.asList(rule.getModes()));
        if (modes.isEmpty()) {
            modes.add(MobileAuthMode.TOKEN);
        }
        String lastErrorMessage = "缺少移动端认证信息";
        for (MobileAuthMode mode : modes) {
            try {
                if (mode == MobileAuthMode.TOKEN) {
                    return authenticateByToken(request);
                }
                if (mode == MobileAuthMode.APP_SECRET) {
                    return authenticateByAppSecret(request);
                }
            } catch (Exception ex) {
                lastErrorMessage = ex.getMessage();
            }
        }
        throw new BizException(HttpServletResponse.SC_UNAUTHORIZED, lastErrorMessage);
    }

    private MobileAppPrincipal authenticateByAppSecret(HttpServletRequest request) {
        if (mobileAppAuthProvider == null) {
            throw new BizException(HttpServletResponse.SC_UNAUTHORIZED, "未配置移动端认证服务");
        }
        String appId = request.getHeader("X-App-Id");
        String appSecret = request.getHeader("X-App-Secret");
        if (!StringUtils.hasText(appId) || !StringUtils.hasText(appSecret)) {
            throw new BizException(HttpServletResponse.SC_UNAUTHORIZED, "缺少移动端应用凭证");
        }
        return mobileAppAuthProvider.verify(appId.trim(), appSecret.trim());
    }

    private MobileAppPrincipal authenticateByToken(HttpServletRequest request) {
        String token = resolveToken(request);
        if (!StringUtils.hasText(token)) {
            throw new BizException(HttpServletResponse.SC_UNAUTHORIZED, "缺少移动端登录令牌");
        }
        TokenSession session = tokenSessionService.getAccessSession(token);
        if (session == null || session.getSystemType() != AuthSystemType.MOBILE) {
            throw new BizException(HttpServletResponse.SC_UNAUTHORIZED, "移动端登录令牌无效或已过期");
        }
        return new MobileAppPrincipal(
            session.getPrincipalId(),
            session.getAppClientId(),
            session.getAppId(),
            session.getAppName(),
            session.getAccount(),
            session.getPermissions(),
            session.getCustomerId(),
            session.getCustomerCode(),
            session.getCustomerSubscribeId(),
            session.getCustomerSubscribeCode()
        );
    }

    private MobileAppPrincipal buildAnonymousPrincipal() {
        return new MobileAppPrincipal(null, null, null, null, null, Collections.<String>emptySet());
    }

    private boolean isAuthenticated(MobileAppPrincipal principal) {
        return principal != null
            && (principal.getPrincipalId() != null
                || principal.getAppClientId() != null
                || StringUtils.hasText(principal.getAppId()));
    }

    private void validateSignature(HttpServletRequest request,
                                   boolean validateTimestamp,
                                   long maxSkewSeconds) throws Exception {
        Map<String, String> signParams = collectSignParams(request);
        String signature = signParams.remove("signature");
        String timestamp = signParams.remove("timestamp");
        if (!StringUtils.hasText(signature) || !StringUtils.hasText(timestamp)) {
            throw new BizException("缺少签名参数");
        }
        if (validateTimestamp && !isTimestampWithinSkew(timestamp, maxSkewSeconds)) {
            throw new BizException("请求时间戳已过期");
        }
        String token = resolveToken(request);
        if (!StringUtils.hasText(token)) {
            throw new BizException("缺少登录令牌");
        }
        String secretKey = requestSecretCacheService.getSecretKey(token);
        if (!StringUtils.hasText(secretKey)) {
            throw new BizException(HttpServletResponse.SC_UNAUTHORIZED, "登录已失效");
        }
        signParams.put("timestamp", timestamp);
        String expected = SignatureUtils.buildSignature(signParams, secretKey);
        if (!expected.equalsIgnoreCase(signature)) {
            throw new BizException(isNonProd() ? "签名错误，正确签名：" + expected : "签名错误");
        }
    }

    private boolean isTimestampWithinSkew(String timestamp, long maxSkewSeconds) {
        try {
            long value = Long.parseLong(timestamp);
            long now = Instant.now().getEpochSecond();
            return Math.abs(now - value) <= maxSkewSeconds;
        } catch (Exception ex) {
            return false;
        }
    }

    private String resolveToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            return authorization.substring(7).trim();
        }
        String token = request.getHeader("X-App-Token");
        return StringUtils.hasText(token) ? token.trim() : null;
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
        String body = resolveCachedBody(request);
        if (StringUtils.hasText(body) && body.trim().startsWith("{")) {
            Map<String, Object> bodyMap = objectMapper.readValue(body, new TypeReference<Map<String, Object>>() {
            });
            result.putAll(SignatureUtils.flattenMap(bodyMap == null ? Collections.<String, Object>emptyMap() : bodyMap));
        }
        return result;
    }

    private String resolveCachedBody(HttpServletRequest request) {
        Object body = request.getAttribute(CACHED_BODY_ATTRIBUTE);
        return body instanceof String ? (String) body : null;
    }

    private String resolveClientMessage(Exception ex) {
        return StringUtils.hasText(ex.getMessage()) ? ex.getMessage() : "认证失败";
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
