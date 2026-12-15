package com.yoao.boot.auth.mobile;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class MobileAppPrincipal {

    private final Long principalId;
    private final Long appClientId;
    private final String appId;
    private final String appName;
    private final String account;
    private final Long customerId;
    private final String customerCode;
    private final Long customerSubscribeId;
    private final String customerSubscribeCode;
    private final Set<String> permissionCodes;

    public MobileAppPrincipal(Long principalId,
                              Long appClientId,
                              String appId,
                              String appName,
                              String account,
                              Collection<String> permissionCodes) {
        this(principalId, appClientId, appId, appName, account, permissionCodes, principalId, null, null, null);
    }

    public MobileAppPrincipal(Long principalId,
                              Long appClientId,
                              String appId,
                              String appName,
                              String account,
                              Collection<String> permissionCodes,
                              Long customerId,
                              String customerCode,
                              Long customerSubscribeId,
                              String customerSubscribeCode) {
        this.principalId = principalId;
        this.appClientId = appClientId;
        this.appId = appId;
        this.appName = appName;
        this.account = account;
        this.customerId = customerId;
        this.customerCode = customerCode;
        this.customerSubscribeId = customerSubscribeId;
        this.customerSubscribeCode = customerSubscribeCode;
        this.permissionCodes = permissionCodes == null
            ? Collections.<String>emptySet()
            : new HashSet<String>(permissionCodes);
    }

    public Long getPrincipalId() { return principalId; }
    public Long getAppClientId() { return appClientId; }
    public String getAppId() { return appId; }
    public String getAppName() { return appName; }
    public String getAccount() { return account; }
    public Long getCustomerId() { return customerId; }
    public String getCustomerCode() { return customerCode; }
    public Long getCustomerSubscribeId() { return customerSubscribeId; }
    public String getCustomerSubscribeCode() { return customerSubscribeCode; }
    public Set<String> getPermissionCodes() { return permissionCodes; }
    public boolean hasPermission(String permissionCode) { return permissionCode != null && permissionCodes.contains(permissionCode); }
}