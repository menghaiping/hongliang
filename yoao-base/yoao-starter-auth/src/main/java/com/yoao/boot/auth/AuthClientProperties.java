package com.yoao.boot.auth;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app.auth.client")
public class AuthClientProperties {

    private List<AppClient> appClients = new ArrayList<AppClient>();

    @Data
    public static class AppClient {

        private String appId;

        private String appSecret;

        private String account;

        private long tokenTtlMinutes = 0;
    }
}
