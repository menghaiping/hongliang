package com.yoao.boot.permission.resolver;

import com.yoao.boot.permission.model.DataPermissionScope;
import com.yoao.boot.permission.model.DataPermissionScopeRequest;

public interface DataPermissionScopeResolver {

    DataPermissionScope resolve(DataPermissionScopeRequest request);
}