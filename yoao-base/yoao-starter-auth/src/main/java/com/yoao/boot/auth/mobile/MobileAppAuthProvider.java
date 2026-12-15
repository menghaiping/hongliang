package com.yoao.boot.auth.mobile;

public interface MobileAppAuthProvider {

    MobileAppPrincipal verify(String appId, String appSecret);

    default MobileAppPrincipal loadByAppId(String appId) {
        throw new UnsupportedOperationException("loadByAppId is not supported");
    }
}
