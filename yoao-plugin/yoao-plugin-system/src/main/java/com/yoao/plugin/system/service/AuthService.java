package com.yoao.plugin.system.service;

import com.yoao.boot.auth.AppClientAuthService;
import com.yoao.boot.auth.AuthClientProperties;
import com.yoao.boot.auth.AuthLoginType;
import com.yoao.boot.auth.TokenSession;
import com.yoao.boot.auth.TokenSessionService;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.cache.RequestSecretCacheService;
import com.yoao.boot.cache.RuntimeConfigStore;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.message.model.MessageChannel;
import com.yoao.boot.message.model.MessageChannelRequest;
import com.yoao.boot.message.model.ChannelMessageSendRequest;
import com.yoao.boot.message.model.MessageSendRequest;
import com.yoao.boot.message.service.MessageClient;
import com.yoao.boot.security.SecurityUser;
import com.yoao.boot.security.SecurityUtils;
import com.yoao.plugin.system.config.SystemRuntimeProperties;
import com.yoao.plugin.system.dto.AppSecretLoginRequest;
import com.yoao.plugin.system.dto.ForgotPasswordResetRequest;
import com.yoao.plugin.system.dto.LoginRequest;
import com.yoao.plugin.system.dto.SmsCodeLoginRequest;
import com.yoao.plugin.system.entity.SystemAppClient;
import com.yoao.plugin.system.entity.SystemMenu;
import com.yoao.plugin.system.entity.SystemOrg;
import com.yoao.plugin.system.entity.SystemRole;
import com.yoao.plugin.system.entity.SystemUser;
import com.yoao.plugin.system.security.SecurityUserDetailsService;
import com.yoao.plugin.system.vo.AppClientView;
import com.yoao.plugin.system.vo.CurrentUserResponse;
import com.yoao.plugin.system.vo.LoginResponse;
import com.yoao.plugin.system.vo.SmsCodeSendResponse;
import com.yoao.plugin.system.vo.EmailCodeSendResponse;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AuthService {

    private static final String SMS_CODE_CACHE_MODULE = "system-auth-sms-code";
    private static final String SMS_CODE_TEMPLATE_KEY = "verify-code";
    private static final String SMS_CODE_PARAM_NAME = "number";
    private static final String EMAIL_CODE_CACHE_MODULE = "system-auth-email-code";
    private static final String EMAIL_CODE_SUBJECT = "密码重置验证码";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Autowired
    private SecurityUserDetailsService userDetailsService;

    @Autowired
    private UserDomainService userDomainService;

    @Autowired
    private AuthorizationService authorizationService;

    @Autowired
    private MenuDomainService menuDomainService;

    @Autowired
    private AppClientDomainService appClientDomainService;

    @Autowired
    private TokenSessionService tokenSessionService;

    @Autowired
    private RequestSecretCacheService requestSecretCacheService;

    @Autowired
    private RedisCacheService redisCacheService;

    @Autowired
    private MessageClient messageClient;

    @Autowired
    private AppClientAuthService appClientAuthService;

    @Autowired
    private AuthClientProperties authClientProperties;

    @Autowired
    private SystemRuntimeProperties runtimeProperties;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CaptchaService captchaService;

    @Autowired
    private RuntimeConfigStore runtimeConfigStore;

    public LoginResponse login(LoginRequest request) {
        captchaService.verifyForLogin(request.getCaptchaId(), request.getCaptchaCode());
        SystemUser user = userDomainService.getByAccount(request.getAccount());
        if (user == null) {
            throw new BizException("error.plugin.system.invalid-account-or-password");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BizException("error.plugin.system.invalid-account-or-password");
        }
        SecurityUser principal = userDetailsService.loadUserById(user.getId());
        return buildLoginResponse(principal, resolveTokenTtlMinutes(user.getTokenTtlMinutes()), AuthLoginType.PASSWORD);
    }

    public SmsCodeSendResponse sendSmsCode(String phone) {
        String normalizedPhone = normalizePhone(phone);
        SystemUser user = userDomainService.getByPhone(normalizedPhone);
        if (user == null) {
            throw new BizException("error.plugin.system.phone-number-not-bound");
        }
        String code = randomCode(runtimeProperties.getSmsCodeLength());
        messageClient.send(buildSmsCodeRequest(normalizedPhone, code));
        redisCacheService.put(SMS_CODE_CACHE_MODULE, normalizedPhone, code, Duration.ofMinutes(runtimeProperties.getSmsCodeTtlMinutes()));
        return new SmsCodeSendResponse(normalizedPhone, runtimeProperties.getSmsCodeTtlMinutes());
    }

    public EmailCodeSendResponse sendEmailCode(String email) {
        String normalizedEmail = normalizeEmail(email);
        SystemUser user = userDomainService.getByEmail(normalizedEmail);
        if (user == null) {
            throw new BizException("error.plugin.system.email-not-bound");
        }
        String code = randomCode(runtimeProperties.getSmsCodeLength());
        messageClient.sendChannel(buildEmailCodeRequest(normalizedEmail, code));
        redisCacheService.put(EMAIL_CODE_CACHE_MODULE, normalizedEmail, code,
            Duration.ofMinutes(runtimeProperties.getSmsCodeTtlMinutes()));
        return new EmailCodeSendResponse(normalizedEmail, runtimeProperties.getSmsCodeTtlMinutes());
    }

    public LoginResponse loginBySmsCode(SmsCodeLoginRequest request) {
        String phone = normalizePhone(request.getPhone());
        verifySmsCode(phone, request.getCode());
        SystemUser user = userDomainService.getByPhone(phone);
        if (user == null) {
            throw new BizException("error.plugin.system.user-not-found");
        }
        SecurityUser principal = userDetailsService.loadUserById(user.getId());
        return buildLoginResponse(principal, resolveTokenTtlMinutes(user.getTokenTtlMinutes()), AuthLoginType.SMS_CODE);
    }

    public void resetPasswordByEmailCode(ForgotPasswordResetRequest request) {
        String email = normalizeEmail(request.getEmail());
        verifyEmailCode(email, request.getCode());
        userDomainService.resetPasswordByEmail(email, request.getNewPassword());
    }

    public LoginResponse loginByAppSecret(AppSecretLoginRequest request) {
        SystemAppClient dbClient = appClientDomainService.getEnabledByAppId(request.getAppId());
        if (dbClient != null) {
            if (!request.getAppSecret().equals(dbClient.getAppSecret())) {
                throw new BizException("error.plugin.system.invalid-app-credentials");
            }
            if (appClientDomainService.isExpired(dbClient)) {
                throw new BizException("error.plugin.system.app-client-expired");
            }
            SecurityUser principal = resolveDbAppClientPrincipal(dbClient);
            return buildLoginResponse(principal, resolveTokenTtlMinutes(dbClient.getTokenTtlMinutes()), AuthLoginType.APP_SECRET);
        }
        AuthClientProperties.AppClient client = appClientAuthService.verify(request.getAppId(), request.getAppSecret());
        SecurityUser principal = userDetailsService.loadUserByUsername(client.getAccount());
        return buildLoginResponse(principal, resolveTokenTtlMinutes(client.getTokenTtlMinutes()), AuthLoginType.APP_SECRET);
    }

    public LoginResponse refresh(String refreshToken) {
        TokenSession session = requireRefreshSession(refreshToken);
        SecurityUser principal = resolvePrincipal(session);
        return buildLoginResponse(
            principal,
            session.getAccessTtlMinutes(),
            StringUtils.hasText(session.getLoginType()) ? session.getLoginType() : AuthLoginType.PASSWORD
        );
    }

    public LoginResponse buildLoginResponse(SecurityUser principal, long ttlMinutes, String loginType) {
        long accessTtlMinutes = ttlMinutes > 0 ? ttlMinutes : runtimeProperties.getJwtTtlMinutes();
        long refreshTtlMinutes = Math.max(runtimeProperties.getJwtRefreshTtlMinutes(), accessTtlMinutes);
        Set<String> permissions = principal.getAuthorities().stream()
            .map(authority -> authority == null ? null : authority.getAuthority())
            .filter(StringUtils::hasText)
            .collect(Collectors.toCollection(LinkedHashSet<String>::new));
        String account = principal.getUsername();
        TokenSession accessSession = new TokenSession(AuthSystemType.ADMIN, TokenSession.ACCESS, principal.getUser().getId(), account, loginType, accessTtlMinutes, permissions);
        TokenSession refreshSession = new TokenSession(AuthSystemType.ADMIN, TokenSession.REFRESH, principal.getUser().getId(), account, loginType, accessTtlMinutes, permissions);
        TokenSessionService.TokenPair tokenPair = tokenSessionService.issueLoginSession(accessSession, accessTtlMinutes, refreshSession, refreshTtlMinutes);
        String secretKey = requestSecretCacheService.issueSecretKey(tokenPair.getAccessToken(), accessTtlMinutes);
        return new LoginResponse(tokenPair.getAccessToken(), "Bearer", accessTtlMinutes, secretKey, tokenPair.getRefreshToken(), refreshTtlMinutes);
    }

    public List<AppClientView> appClients() {
        Map<String, AppClientView> results = new LinkedHashMap<String, AppClientView>();
        for (AppClientView item : appClientDomainService.listEnabled()) {
            results.put(item.getAppId(), item);
        }
        for (AppClientView item : authClientProperties.getAppClients().stream().map(client -> {
            AppClientView view = new AppClientView();
            view.setAppId(client.getAppId());
            view.setAppName(client.getAppId());
            view.setClientType("mobile");
            view.setStatus(1);
            return view;
        }).toList()) {
            results.putIfAbsent(item.getAppId(), item);
        }
        return new ArrayList<AppClientView>(results.values());
    }

    public CurrentUserResponse currentUser() {
        SecurityUser securityUser = SecurityUtils.currentUser();
        SystemUser user = userDomainService.getById(securityUser.getUser().getId());
        if (user == null) {
            throw new BizException("error.plugin.system.user-not-found");
        }
        List<SystemOrg> orgs = userDomainService.listOrgsByUserId(user.getId());
        List<Long> orgIds = orgs.stream().map(SystemOrg::getId).collect(Collectors.toList());
        List<String> orgNames = orgs.stream().map(SystemOrg::getName).collect(Collectors.toList());
        SystemOrg primaryOrg = orgs.isEmpty() ? null : orgs.get(0);
        List<SystemRole> roles = authorizationService.listRolesByUserId(user.getId());
        List<SystemMenu> menus = authorizationService.listMenusByUserId(user.getId());
        List<String> permissions = menus.stream()
            .map(SystemMenu::getPermissionCode)
            .filter(value -> value != null && !value.trim().isEmpty())
            .distinct()
            .collect(Collectors.toList());
        CurrentUserResponse response = new CurrentUserResponse();
        response.setUserId(user.getId());
        response.setUserCode(user.getCode());
        response.setUsername(user.getUsername());
        response.setAccount(user.getAccount());
        response.setOrgId(primaryOrg == null ? null : primaryOrg.getId());
        response.setOrgName(primaryOrg == null ? null : primaryOrg.getName());
        response.setOrgIds(orgIds);
        response.setOrgNames(orgNames);
        response.setRoleCodes(roles.stream().map(SystemRole::getCode).collect(Collectors.toList()));
        response.setRoleNames(roles.stream().map(SystemRole::getName).collect(Collectors.toList()));
        response.setPermissions(permissions);
        response.setMenus(menuDomainService.buildTree(menus).stream()
            .filter(item -> item.getVisible() != null && item.getVisible() == 1)
            .collect(Collectors.toList()));
        return response;
    }

    private SecurityUser resolveDbAppClientPrincipal(SystemAppClient client) {
        if (client.getUserCode() != null && !client.getUserCode().trim().isEmpty()) {
            SystemUser user = userDomainService.getByCode(client.getUserCode());
            if (user == null) {
                throw new BizException("error.plugin.system.associated-user-not-found");
            }
            return userDetailsService.loadUserById(user.getId());
        }
        return userDetailsService.loadUserByUsername(client.getAccount());
    }

    private TokenSession requireRefreshSession(String refreshToken) {
        TokenSession session = tokenSessionService.getRefreshSession(requireText(refreshToken, "Refresh token must not be blank"));
        if (session == null) {
            throw new BizException("Refresh token is invalid or expired");
        }
        return session;
    }

    private SecurityUser resolvePrincipal(TokenSession session) {
        if (session.getPrincipalId() != null) {
            return userDetailsService.loadUserById(session.getPrincipalId());
        }
        return userDetailsService.loadUserByUsername(session.getAccount());
    }

    private long resolveTokenTtlMinutes(Long tokenTtlMinutes) {
        return tokenTtlMinutes != null && tokenTtlMinutes > 0 ? tokenTtlMinutes : runtimeProperties.getJwtTtlMinutes();
    }

    private MessageSendRequest buildSmsCodeRequest(String phone, String code) {
        Map<String, String> params = new LinkedHashMap<String, String>();
        params.put(SMS_CODE_PARAM_NAME, code);
        return new MessageSendRequest(
            SMS_CODE_TEMPLATE_KEY,
            params,
            Collections.singletonList(MessageChannelRequest.of(MessageChannel.SMS, phone))
        );
    }

    private ChannelMessageSendRequest buildEmailCodeRequest(String email, String code) {
        ChannelMessageSendRequest request = new ChannelMessageSendRequest();
        request.setChannel(MessageChannel.EMAIL);
        request.setTemplateKey("forgot-password-email-code");
        request.setRecipient(email);
        request.setSubject(EMAIL_CODE_SUBJECT);
        request.setContent("您的密码重置验证码是：" + code + "，有效期 "
            + runtimeProperties.getSmsCodeTtlMinutes() + " 分钟。若非本人操作，请忽略此邮件。");
        request.setHtml(Boolean.FALSE);
        return request;
    }

    private void verifySmsCode(String phone, String code) {
        String normalizedCode = requireText(code, "Verification code must not be blank");
        if (isSmsVerifySkipped(phone)) {
            redisCacheService.delete(SMS_CODE_CACHE_MODULE, phone);
            return;
        }
        String cached = redisCacheService.get(SMS_CODE_CACHE_MODULE, phone, String.class);
        if (cached == null) {
            throw new BizException("Verification code does not exist or has expired");
        }
        if (!cached.equals(normalizedCode)) {
            throw new BizException("Verification code is incorrect");
        }
        redisCacheService.delete(SMS_CODE_CACHE_MODULE, phone);
    }

    /**
     * 判断手机号是否命中热刷新配置的跳过验证白名单。
     */
    private boolean isSmsVerifySkipped(String phone) {
        String skipPhones = runtimeConfigStore.get(GlobalConstant.SMS_CODE_SKIP_PHONES_KEY);
        if (!StringUtils.hasText(skipPhones)) {
            return false;
        }
        for (String item : skipPhones.split(",")) {
            if (phone.equals(item.trim())) {
                return true;
            }
        }
        return false;
    }

    private void verifyEmailCode(String email, String code) {
        String normalizedCode = requireText(code, "Verification code must not be blank");
        String cached = redisCacheService.get(EMAIL_CODE_CACHE_MODULE, email, String.class);
        if (cached == null) {
            throw new BizException("Verification code does not exist or has expired");
        }
        if (!cached.equals(normalizedCode)) {
            throw new BizException("Verification code is incorrect");
        }
        redisCacheService.delete(EMAIL_CODE_CACHE_MODULE, email);
    }

    private String randomCode(int length) {
        int actualLength = length > 0 ? length : 6;
        StringBuilder builder = new StringBuilder(actualLength);
        for (int i = 0; i < actualLength; i++) {
            builder.append(RANDOM.nextInt(10));
        }
        return builder.toString();
    }

    private String normalizePhone(String phone) {
        return requireText(phone, "Phone number must not be blank");
    }

    private String normalizeEmail(String email) {
        return requireText(email, "Email must not be blank").toLowerCase(java.util.Locale.ROOT);
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BizException(message);
        }
        return value.trim();
    }
}

