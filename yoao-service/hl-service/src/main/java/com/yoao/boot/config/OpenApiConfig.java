package com.yoao.boot.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * openAPI配置类。
 */
@Configuration
public class OpenApiConfig {

    /**
     * 处理openAPI。
     */
    @Bean
    public OpenAPI adminOpenApi() {
        return new OpenAPI().info(new Info()
            .title("宏亮系统 API")
            .description("覆盖认证、组织、用户、角色、菜单等核心模块")
            .version("1.0.0"));
    }
}

