package com.yoao.boot.auth;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class CurrentLoginUser {

    private final CurrentLoginUserType type;
    private final Long userId;
    private final String account;
    private final String username;
    private final Integer status;
    private final Long appClientId;
    private final String appId;
    private final String appName;
    private final Long customerId;
    private final String customerCode;
    private final Long customerSubscribeId;
    private final String customerSubscribeCode;
    private final Set<String> permissions;

    private CurrentLoginUser(Builder builder) {
        this.type = builder.type;
        this.userId = builder.userId;
        this.account = builder.account;
        this.username = builder.username;
        this.status = builder.status;
        this.appClientId = builder.appClientId;
        this.appId = builder.appId;
        this.appName = builder.appName;
        this.customerId = builder.customerId;
        this.customerCode = builder.customerCode;
        this.customerSubscribeId = builder.customerSubscribeId;
        this.customerSubscribeCode = builder.customerSubscribeCode;
        this.permissions = builder.permissions == null
            ? Collections.<String>emptySet()
            : Collections.unmodifiableSet(new LinkedHashSet<String>(builder.permissions));
    }

    public static Builder builder(CurrentLoginUserType type) {
        return new Builder(type);
    }

    public CurrentLoginUserType getType() { return type; }
    public Long getUserId() { return userId; }
    public String getAccount() { return account; }
    public String getUsername() { return username; }
    public Integer getStatus() { return status; }
    public Long getAppClientId() { return appClientId; }
    public String getAppId() { return appId; }
    public String getAppName() { return appName; }
    public Long getCustomerId() { return customerId; }
    public String getCustomerCode() { return customerCode; }
    public Long getCustomerSubscribeId() { return customerSubscribeId; }
    public String getCustomerSubscribeCode() { return customerSubscribeCode; }
    public Set<String> getPermissions() { return permissions; }
    public boolean isAdmin() { return CurrentLoginUserType.ADMIN == type; }
    public boolean isMobile() { return CurrentLoginUserType.MOBILE == type; }
    public boolean hasPermission(String permission) { return permission != null && permissions.contains(permission); }

    public static class Builder {
        private final CurrentLoginUserType type;
        private Long userId;
        private String account;
        private String username;
        private Integer status;
        private Long appClientId;
        private String appId;
        private String appName;
        private Long customerId;
        private String customerCode;
        private Long customerSubscribeId;
        private String customerSubscribeCode;
        private Set<String> permissions;

        private Builder(CurrentLoginUserType type) {
            this.type = type;
        }

        public Builder userId(Long userId) { this.userId = userId; return this; }
        public Builder account(String account) { this.account = account; return this; }
        public Builder username(String username) { this.username = username; return this; }
        public Builder status(Integer status) { this.status = status; return this; }
        public Builder appClientId(Long appClientId) { this.appClientId = appClientId; return this; }
        public Builder appId(String appId) { this.appId = appId; return this; }
        public Builder appName(String appName) { this.appName = appName; return this; }
        public Builder customerId(Long customerId) { this.customerId = customerId; return this; }
        public Builder customerCode(String customerCode) { this.customerCode = customerCode; return this; }
        public Builder customerSubscribeId(Long customerSubscribeId) { this.customerSubscribeId = customerSubscribeId; return this; }
        public Builder customerSubscribeCode(String customerSubscribeCode) { this.customerSubscribeCode = customerSubscribeCode; return this; }
        public Builder permissions(Set<String> permissions) { this.permissions = permissions; return this; }
        public CurrentLoginUser build() { return new CurrentLoginUser(this); }
    }
}