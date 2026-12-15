package com.yoao.boot.permission.service;

import com.yoao.boot.auth.CurrentLoginUser;
import com.yoao.boot.auth.CurrentUserUtils;
import com.yoao.boot.permission.context.DataPermissionContext;
import com.yoao.boot.permission.model.DataPermissionRule;
import com.yoao.boot.permission.model.DataPermissionScope;
import com.yoao.boot.permission.model.DataPermissionScopeRequest;
import com.yoao.boot.permission.resolver.DataPermissionScopeResolver;
import com.yoao.boot.permission.resolver.DefaultDataPermissionScopeResolver;
import org.springframework.beans.factory.ObjectProvider;

public class DataPermissionService {

    private final ObjectProvider<DataPermissionScopeResolver> scopeResolverProvider;
    private final DataPermissionScopeResolver fallbackResolver = new DefaultDataPermissionScopeResolver();

    public DataPermissionService(ObjectProvider<DataPermissionScopeResolver> scopeResolverProvider) {
        this.scopeResolverProvider = scopeResolverProvider;
    }

    public DataPermissionScope resolveScope(DataPermissionRule rule) {
        CurrentLoginUser user = CurrentUserUtils.currentUserOrNull();
        if (user == null) {
            return DataPermissionScope.cacheMissing();
        }
        DataPermissionScopeResolver scopeResolver = scopeResolverProvider.getIfAvailable();
        if (scopeResolver == null) {
            scopeResolver = fallbackResolver;
        }
        DataPermissionContext.enterIgnore();
        try {
            return scopeResolver.resolve(new DataPermissionScopeRequest(user, rule));
        } finally {
            DataPermissionContext.exitIgnore();
        }
    }
}