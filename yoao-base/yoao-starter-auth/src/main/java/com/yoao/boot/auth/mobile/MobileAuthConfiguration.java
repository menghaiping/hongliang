package com.yoao.boot.auth.mobile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoao.boot.auth.TokenSessionService;
import com.yoao.boot.auth.signature.AuthSystemSignatureInterceptor;
import com.yoao.boot.cache.RequestSecretCacheService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class MobileAuthConfiguration {

    @Bean
    public MobileAuthInterceptor starterMobileAuthInterceptor(ObjectProvider<MobileAppAuthProvider> mobileAppAuthProvider,
                                                              TokenSessionService tokenSessionService,
                                                              ObjectMapper objectMapper,
                                                              RequestSecretCacheService requestSecretCacheService,
                                                              Environment environment) {
        return new MobileAuthInterceptor(
            mobileAppAuthProvider.getIfAvailable(),
            tokenSessionService,
            objectMapper,
            requestSecretCacheService,
            environment
        );
    }

    @Bean
    public CachedBodyRequestFilter cachedBodyRequestFilter() {
        return new CachedBodyRequestFilter();
    }

    @Bean
    public AuthSystemSignatureInterceptor starterAuthSystemSignatureInterceptor(ObjectMapper objectMapper,
                                                                                RequestSecretCacheService requestSecretCacheService,
                                                                                Environment environment,
                                                                                TokenSessionService tokenSessionService) {
        return new AuthSystemSignatureInterceptor(
            objectMapper,
            requestSecretCacheService,
            environment,
            tokenSessionService
        );
    }

    @Bean
    public WebMvcConfigurer starterAuthWebMvcConfigurer(MobileAuthInterceptor starterMobileAuthInterceptor,
                                                        AuthSystemSignatureInterceptor starterAuthSystemSignatureInterceptor) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(starterMobileAuthInterceptor).addPathPatterns("/api/**");
                registry.addInterceptor(starterAuthSystemSignatureInterceptor).addPathPatterns("/api/**");
            }
        };
    }
}
