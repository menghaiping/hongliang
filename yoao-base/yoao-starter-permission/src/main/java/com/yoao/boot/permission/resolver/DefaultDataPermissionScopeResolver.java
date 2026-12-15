package com.yoao.boot.permission.resolver;

import com.yoao.boot.permission.model.DataPermissionScope;
import com.yoao.boot.permission.model.DataPermissionScopeRequest;

/**
 * Default resolver keeps data permission open until a business module provides cached scope values.
 */
public class DefaultDataPermissionScopeResolver implements DataPermissionScopeResolver {

    @Override
    public DataPermissionScope resolve(DataPermissionScopeRequest request) {
        return DataPermissionScope.cacheMissing();
    }
}