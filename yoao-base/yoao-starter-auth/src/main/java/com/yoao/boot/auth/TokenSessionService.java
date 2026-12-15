package com.yoao.boot.auth;

import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.cache.RedisProperties;
import com.yoao.boot.cache.RequestSecretCacheService;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Collection;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 分布式登录会话服务。
 */
@Service
public class TokenSessionService {

    private static final String MODULE = "auth-session";
    private static final String USER_MODULE = "auth-session-user";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final RedisCacheService redisCacheService;
    private final RedisProperties redisProperties;
    private final RequestSecretCacheService requestSecretCacheService;

    public TokenSessionService(RedisCacheService redisCacheService,
                               RedisProperties redisProperties,
                               RequestSecretCacheService requestSecretCacheService) {
        this.redisCacheService = redisCacheService;
        this.redisProperties = redisProperties;
        this.requestSecretCacheService = requestSecretCacheService;
    }

    public String issueAccessToken(AuthSystemType system,
                                   Long principalId,
                                   String account,
                                   String loginType,
                                   long ttlMinutes,
                                   Collection<String> permissions) {
        return issue(system, TokenSession.ACCESS, principalId, account, loginType, ttlMinutes, ttlMinutes, permissions);
    }

    public String issueRefreshToken(AuthSystemType system,
                                    Long principalId,
                                    String account,
                                    String loginType,
                                    long ttlMinutes,
                                    long accessTtlMinutes,
                                    Collection<String> permissions) {
        return issue(system, TokenSession.REFRESH, principalId, account, loginType, ttlMinutes, accessTtlMinutes, permissions);
    }

    public String issueSession(TokenSession session, long ttlMinutes) {
        long actualTtlMinutes = ttlMinutes > 0 ? ttlMinutes : redisProperties.getTokenTtlMinutes();
        String token = randomToken();
        redisCacheService.put(MODULE, token, session, Duration.ofMinutes(actualTtlMinutes));
        return token;
    }

    public TokenPair issueLoginSession(TokenSession accessSession,
                                       long accessTtlMinutes,
                                       TokenSession refreshSession,
                                       long refreshTtlMinutes) {
        String userSessionKey = userSessionKey(accessSession);
        if (!StringUtils.hasText(userSessionKey)) {
            throw new IllegalArgumentException("登录会话缺少用户标识");
        }
        evictUserSession(userSessionKey);
        String token = issueSession(accessSession, accessTtlMinutes);
        String refresh = issueSession(refreshSession, refreshTtlMinutes);
        long actualRefreshTtlMinutes = refreshTtlMinutes > 0 ? refreshTtlMinutes : redisProperties.getTokenTtlMinutes();
        TokenPair tokenPair = new TokenPair(token, refresh);
        redisCacheService.put(USER_MODULE, userSessionKey, tokenPair, Duration.ofMinutes(actualRefreshTtlMinutes));
        return tokenPair;
    }

    public TokenSession getAccessSession(String token) {
        return getSession(token, TokenSession.ACCESS);
    }

    public TokenSession getRefreshSession(String token) {
        return getSession(token, TokenSession.REFRESH);
    }

    public TokenSession getSession(String token) {
        if (!StringUtils.hasText(token)) {
            return null;
        }
        return redisCacheService.get(MODULE, token.trim(), TokenSession.class);
    }

    public void evict(String token) {
        if (StringUtils.hasText(token)) {
            redisCacheService.delete(MODULE, token.trim());
        }
    }

    public void evictByPrincipal(AuthSystemType system, Long principalId) {
        if (system == null || principalId == null) {
            return;
        }
        String userSessionKey = system.getCode() + ":id:" + principalId;
        evictUserSession(userSessionKey);
    }

    public void evictUserSession(TokenSession session) {
        String userSessionKey = userSessionKey(session);
        if (StringUtils.hasText(userSessionKey)) {
            evictUserSession(userSessionKey);
        }
    }

    private void evictUserSession(String userSessionKey) {
        TokenPair oldPair = redisCacheService.get(USER_MODULE, userSessionKey, TokenPair.class);
        if (oldPair != null) {
            evict(oldPair.getAccessToken());
            evict(oldPair.getRefreshToken());
            requestSecretCacheService.evictSecretKey(oldPair.getAccessToken());
        }
        redisCacheService.delete(USER_MODULE, userSessionKey);
    }

    private TokenSession getSession(String token, String expectedUse) {
        TokenSession session = getSession(token);
        if (session == null || !expectedUse.equals(session.getTokenUse())) {
            return null;
        }
        return isCurrentToken(token, session, expectedUse) ? session : null;
    }

    private boolean isCurrentToken(String token, TokenSession session, String expectedUse) {
        String userSessionKey = userSessionKey(session);
        if (!StringUtils.hasText(token) || !StringUtils.hasText(userSessionKey)) {
            return false;
        }
        TokenPair currentPair = redisCacheService.get(USER_MODULE, userSessionKey, TokenPair.class);
        if (currentPair == null) {
            return false;
        }
        String currentToken = TokenSession.ACCESS.equals(expectedUse)
            ? currentPair.getAccessToken()
            : currentPair.getRefreshToken();
        return token.trim().equals(currentToken);
    }

    private String issue(AuthSystemType system,
                         String tokenUse,
                         Long principalId,
                         String account,
                         String loginType,
                         long ttlMinutes,
                         long accessTtlMinutes,
                         Collection<String> permissions) {
        long actualTtlMinutes = ttlMinutes > 0 ? ttlMinutes : redisProperties.getTokenTtlMinutes();
        long actualAccessTtlMinutes = accessTtlMinutes > 0 ? accessTtlMinutes : redisProperties.getTokenTtlMinutes();
        TokenSession session = new TokenSession(
            system,
            tokenUse,
            principalId,
            account,
            loginType,
            actualAccessTtlMinutes,
            permissions
        );
        return issueSession(session, actualTtlMinutes);
    }

    private String randomToken() {
        byte[] bytes = new byte[144];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String userSessionKey(TokenSession session) {
        if (session == null) {
            return null;
        }
        String system = StringUtils.hasText(session.getSystem()) ? session.getSystem().trim() : "unknown";
        if (session.getPrincipalId() != null) {
            return system + ":id:" + session.getPrincipalId();
        }
        if (StringUtils.hasText(session.getAccount())) {
            return system + ":account:" + session.getAccount().trim();
        }
        return null;
    }

    public static class TokenPair {
        private String accessToken;
        private String refreshToken;

        public TokenPair() {
        }

        public TokenPair(String accessToken, String refreshToken) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
        }

        public String getAccessToken() { return accessToken; }
        public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
        public String getRefreshToken() { return refreshToken; }
        public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
    }
}
