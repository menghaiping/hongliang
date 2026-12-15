package com.yoao.boot.security;

import com.yoao.boot.exception.BizException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * 处理数据。
     */
    public static Authentication authentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * 处理用户。
     */
    public static SecurityUser currentUser() {
        Authentication authentication = authentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof SecurityUser)) {
            throw new BizException("当前未登录");
        }
        return (SecurityUser) authentication.getPrincipal();
    }

    /**
     * 处理用户ID。
     */
    public static Long currentUserId() {
        return currentUser().getUser().getId();
    }
}
