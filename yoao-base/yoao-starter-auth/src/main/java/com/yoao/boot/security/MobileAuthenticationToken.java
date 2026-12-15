package com.yoao.boot.security;

import com.yoao.boot.auth.mobile.MobileAppPrincipal;
import java.util.Collections;
import org.springframework.security.authentication.AbstractAuthenticationToken;

public class MobileAuthenticationToken extends AbstractAuthenticationToken {

    private final MobileAppPrincipal principal;

    public MobileAuthenticationToken(MobileAppPrincipal principal) {
        super(Collections.emptyList());
        this.principal = principal;
        setAuthenticated(principal != null && principal.getPrincipalId() != null);
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public MobileAppPrincipal getPrincipal() {
        return principal;
    }
}
