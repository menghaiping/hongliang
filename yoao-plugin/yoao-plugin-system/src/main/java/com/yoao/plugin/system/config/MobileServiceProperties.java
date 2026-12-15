package com.yoao.plugin.system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.mobile-service")
public class MobileServiceProperties {

    private String baseUrl = "http://localhost:8081";
}
