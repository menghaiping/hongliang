package com.yoao.boot.auth.mobile;

import com.yoao.boot.auth.AppClientAuthService;
import com.yoao.boot.auth.AuthClientProperties;
import com.yoao.boot.exception.BizException;
import java.util.Collections;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnMissingBean(MobileAppAuthProvider.class)
public class DefaultMobileAppAuthProvider implements MobileAppAuthProvider {

    private final AppClientAuthService appClientAuthService;
    private final AuthClientProperties authClientProperties;

    public DefaultMobileAppAuthProvider(AppClientAuthService appClientAuthService,
                                        AuthClientProperties authClientProperties) {
        this.appClientAuthService = appClientAuthService;
        this.authClientProperties = authClientProperties;
    }

    @Override
    public MobileAppPrincipal verify(String appId, String appSecret) {
        AuthClientProperties.AppClient client = appClientAuthService.verify(appId, appSecret);
        return toPrincipal(client);
    }

    @Override
    public MobileAppPrincipal loadByAppId(String appId) {
        List<AuthClientProperties.AppClient> clients = authClientProperties.getAppClients();
        for (AuthClientProperties.AppClient client : clients) {
            if (appId.equals(client.getAppId())) {
                return toPrincipal(client);
            }
        }
        throw new BizException("Invalid appId");
    }

    private MobileAppPrincipal toPrincipal(AuthClientProperties.AppClient client) {
        return new MobileAppPrincipal(
            null,
            null,
            client.getAppId(),
            client.getAppId(),
            client.getAccount(),
            Collections.<String>emptySet()
        );
    }
}
