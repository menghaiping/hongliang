package com.yoao.boot.permission.model;

import com.yoao.boot.auth.CurrentLoginUser;

public class DataPermissionScopeRequest {

    private final CurrentLoginUser user;
    private final DataPermissionRule rule;

    public DataPermissionScopeRequest(CurrentLoginUser user, DataPermissionRule rule) {
        this.user = user;
        this.rule = rule;
    }

    public CurrentLoginUser getUser() { return user; }
    public DataPermissionRule getRule() { return rule; }
}