package com.yoao.boot.auth.annotation;

import com.yoao.boot.auth.TokenSession;
import com.yoao.boot.auth.TokenSessionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;

public final class AuthSystemResolver {

    private AuthSystemResolver() {
    }

    public static AuthSystemRule resolveRule(HandlerMethod handlerMethod) {
        AuthSystem authSystem = resolveAnnotation(handlerMethod);
        return authSystem == null ? AuthSystemRule.defaultFor(AuthSystemType.ADMIN) : AuthSystemRule.from(authSystem);
    }

    public static AuthSystemRule resolveRule(HandlerMethod handlerMethod,
                                             HttpServletRequest request,
                                             TokenSessionService tokenSessionService) {
        AuthSystem authSystem = resolveAnnotation(handlerMethod);
        return authSystem == null
            ? AuthSystemRule.defaultFor(resolveTokenSystem(request, tokenSessionService))
            : AuthSystemRule.from(authSystem);
    }

    public static boolean hasAnnotation(HandlerMethod handlerMethod) {
        return resolveAnnotation(handlerMethod) != null;
    }

    public static boolean supports(HandlerMethod handlerMethod, AuthSystemType system) {
        return resolveRule(handlerMethod).supports(system);
    }

    public static AuthSystemType resolveTokenSystem(HttpServletRequest request,
                                                    TokenSessionService tokenSessionService) {
        String token = resolveToken(request);
        if (!StringUtils.hasText(token) || tokenSessionService == null) {
            return AuthSystemType.ADMIN;
        }
        return resolveTokenSystem(tokenSessionService.getSession(token));
    }

    public static AuthSystemType resolveTokenSystem(TokenSession session) {
        return session == null || session.getSystemType() == null
            ? AuthSystemType.ADMIN
            : session.getSystemType();
    }

    private static AuthSystem resolveAnnotation(HandlerMethod handlerMethod) {
        AuthSystem methodAnnotation = handlerMethod.getMethodAnnotation(AuthSystem.class);
        if (methodAnnotation != null) {
            return methodAnnotation;
        }
        return handlerMethod.getBeanType().getAnnotation(AuthSystem.class);
    }

    private static String resolveToken(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String authorization = request.getHeader("Authorization");
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            return authorization.substring(7).trim();
        }
        String token = request.getHeader("X-App-Token");
        return StringUtils.hasText(token) ? token.trim() : null;
    }
}
