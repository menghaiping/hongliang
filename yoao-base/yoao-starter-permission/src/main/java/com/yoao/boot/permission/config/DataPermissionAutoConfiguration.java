package com.yoao.boot.permission.config;

import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.yoao.boot.permission.aspect.DataPermissionAspect;
import com.yoao.boot.permission.resolver.DataPermissionScopeResolver;
import com.yoao.boot.permission.service.DataPermissionService;
import com.yoao.boot.permission.sql.DataPermissionInnerInterceptor;
import com.yoao.boot.permission.sql.DataPermissionSqlBuilder;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

@Configuration
@EnableConfigurationProperties(DataPermissionProperties.class)
public class DataPermissionAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public DataPermissionAspect dataPermissionAspect(DataPermissionProperties properties) {
        return new DataPermissionAspect(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public DataPermissionService dataPermissionService(ObjectProvider<DataPermissionScopeResolver> scopeResolverProvider) {
        return new DataPermissionService(scopeResolverProvider);
    }

    @Bean
    @ConditionalOnMissingBean
    public DataPermissionSqlBuilder dataPermissionSqlBuilder() {
        return new DataPermissionSqlBuilder();
    }

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @ConditionalOnClass(InnerInterceptor.class)
    @ConditionalOnMissingBean(DataPermissionInnerInterceptor.class)
    public InnerInterceptor dataPermissionInnerInterceptor(DataPermissionProperties properties,
                                                           DataPermissionService dataPermissionService,
                                                           DataPermissionSqlBuilder sqlBuilder) {
        return new DataPermissionInnerInterceptor(properties, dataPermissionService, sqlBuilder);
    }
}
