package com.yoao.boot.auth;

import com.yoao.boot.exception.BizException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AppClientAuthService {

    private final AuthClientProperties authClientProperties;

    public AppClientAuthService(AuthClientProperties authClientProperties) {
        this.authClientProperties = authClientProperties;
    }

    public AuthClientProperties.AppClient verify(String appId, String appSecret) {
        List<AuthClientProperties.AppClient> clients = authClientProperties.getAppClients();
        for (AuthClientProperties.AppClient client : clients) {
            if (appId.equals(client.getAppId()) && appSecret.equals(client.getAppSecret())) {
                return client;
            }
        }
        throw new BizException("Invalid appId or appSecret");
    }
}
