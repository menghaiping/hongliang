package com.yoao.boot.auth;

import com.yoao.boot.auth.mobile.MobileAppPrincipal;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.security.AuthUserInfo;
import com.yoao.boot.security.SecurityUser;
import com.yoao.boot.security.SecurityUtils;
import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

public final class CurrentUserUtils {

    private CurrentUserUtils() {
    }

    public static CurrentLoginUser currentUser() {
        CurrentLoginUser currentUser = currentUserOrNull();
        if (currentUser == null) {
            throw new BizException("请先登录");
        }
        return currentUser;
    }

    public static CurrentLoginUser currentUserOrNull() {
        Authentication authentication = SecurityUtils.authentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof SecurityUser) {
            return buildAdminUser((SecurityUser) principal);
        }
        if (principal instanceof MobileAppPrincipal) {
            return buildMobileUser((MobileAppPrincipal) principal);
        }
        return null;
    }

    public static CurrentLoginUser currentAdminUser() {
        CurrentLoginUser currentUser = currentAdminUserOrNull();
        if (currentUser == null) {
            throw new BizException("请先登录");
        }
        return currentUser;
    }

    public static CurrentLoginUser currentAdminUserOrNull() {
        CurrentLoginUser currentUser = currentUserOrNull();
        return currentUser != null && currentUser.isAdmin() ? currentUser : null;
    }

    public static CurrentLoginUser currentMobileUser() {
        CurrentLoginUser currentUser = currentMobileUserOrNull();
        if (currentUser == null) {
            throw new BizException("请先登录");
        }
        return currentUser;
    }

    public static CurrentLoginUser currentMobileUserOrNull() {
        CurrentLoginUser currentUser = currentUserOrNull();
        return currentUser != null && currentUser.isMobile() ? currentUser : null;
    }

    public static Long currentUserId() {
        return currentUser().getUserId();
    }

    public static Long currentAdminUserId() {
        return currentAdminUser().getUserId();
    }

    public static Long currentMobileUserId() {
        return currentMobileUser().getUserId();
    }

    private static CurrentLoginUser buildAdminUser(SecurityUser securityUser) {
        AuthUserInfo user = securityUser.getUser();
        return CurrentLoginUser.builder(CurrentLoginUserType.ADMIN)
            .userId(user.getId())
            .account(user.getAccount())
            .username(user.getUsername())
            .status(user.getStatus())
            .permissions(resolveAuthorities(securityUser))
            .build();
    }

    private static CurrentLoginUser buildMobileUser(MobileAppPrincipal principal) {
        return CurrentLoginUser.builder(CurrentLoginUserType.MOBILE)
            .userId(principal.getPrincipalId())
            .account(principal.getAccount())
            .username(principal.getAccount())
            .appClientId(principal.getAppClientId())
            .appId(principal.getAppId())
            .appName(principal.getAppName())
            .customerId(principal.getCustomerId())
            .customerCode(principal.getCustomerCode())
            .customerSubscribeId(principal.getCustomerSubscribeId())
            .customerSubscribeCode(principal.getCustomerSubscribeCode())
            .permissions(principal.getPermissionCodes())
            .build();
    }

    private static Set<String> resolveAuthorities(SecurityUser securityUser) {
        Set<String> permissions = new LinkedHashSet<String>();
        for (GrantedAuthority authority : securityUser.getAuthorities()) {
            if (authority != null && authority.getAuthority() != null) {
                permissions.add(authority.getAuthority());
            }
        }
        return permissions;
    }
}
