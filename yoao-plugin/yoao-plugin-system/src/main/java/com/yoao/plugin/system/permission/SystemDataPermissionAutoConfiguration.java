package com.yoao.plugin.system.permission;

import com.yoao.boot.permission.resolver.DataPermissionScopeResolver;
import com.yoao.plugin.system.cache.OrgCacheTask;
import com.yoao.plugin.system.service.UserDomainService;
import com.yoao.plugin.system.service.DataRoleDomainService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(name = "com.yoao.boot.permission.resolver.DataPermissionScopeResolver")
public class SystemDataPermissionAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(DataPermissionScopeResolver.class)
    public DataPermissionScopeResolver systemDataPermissionScopeResolver(UserDomainService userDomainService,
                                                                         OrgCacheTask orgCacheTask,
                                                                         DataRoleDomainService dataRoleDomainService) {
        return new SystemDataPermissionScopeResolver(userDomainService, orgCacheTask, dataRoleDomainService);
    }
}
