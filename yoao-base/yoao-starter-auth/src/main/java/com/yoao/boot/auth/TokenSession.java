package com.yoao.boot.auth;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yoao.boot.auth.annotation.AuthSystemType;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Redis 中保存的登录会话。
 *
 * <p>令牌本身只作为 Redis key 返回给客户端，身份信息和权限均从该会话读取。</p>
 */
public class TokenSession {

    public static final String ACCESS = "access";
    public static final String REFRESH = "refresh";

    private String system;
    private String tokenUse;
    private Long principalId;
    private String account;
    private String loginType;
    private long accessTtlMinutes;
    private Set<String> permissions = new LinkedHashSet<String>();
    private Long appClientId;
    private String appId;
    private String appName;
    private Long customerId;
    private String customerCode;
    private Long customerSubscribeId;
    private String customerSubscribeCode;

    public TokenSession() {
    }

    public TokenSession(AuthSystemType system,
                        String tokenUse,
                        Long principalId,
                        String account,
                        String loginType,
                        long accessTtlMinutes,
                        Collection<String> permissions) {
        this.system = system == null ? null : system.getCode();
        this.tokenUse = tokenUse;
        this.principalId = principalId;
        this.account = account;
        this.loginType = loginType;
        this.accessTtlMinutes = accessTtlMinutes;
        setPermissions(permissions);
    }

    @JsonIgnore
    public boolean isAccessToken() {
        return ACCESS.equals(tokenUse);
    }

    @JsonIgnore
    public boolean isRefreshToken() {
        return REFRESH.equals(tokenUse);
    }

    @JsonIgnore
    public AuthSystemType getSystemType() {
        if (system == null) {
            return null;
        }
        for (AuthSystemType item : AuthSystemType.values()) {
            if (item.getCode().equalsIgnoreCase(system) || item.name().equalsIgnoreCase(system)) {
                return item;
            }
        }
        return null;
    }

    public Set<String> getPermissions() {
        return permissions == null
            ? Collections.<String>emptySet()
            : Collections.unmodifiableSet(permissions);
    }

    public String getSystem() { return system; }
    public void setSystem(String system) { this.system = system; }
    public String getTokenUse() { return tokenUse; }
    public void setTokenUse(String tokenUse) { this.tokenUse = tokenUse; }
    public Long getPrincipalId() { return principalId; }
    public void setPrincipalId(Long principalId) { this.principalId = principalId; }
    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }
    public String getLoginType() { return loginType; }
    public void setLoginType(String loginType) { this.loginType = loginType; }
    public long getAccessTtlMinutes() { return accessTtlMinutes; }
    public void setAccessTtlMinutes(long accessTtlMinutes) { this.accessTtlMinutes = accessTtlMinutes; }
    public void setPermissions(Collection<String> permissions) {
        this.permissions = permissions == null
            ? new LinkedHashSet<String>()
            : new LinkedHashSet<String>(permissions);
    }
    public Long getAppClientId() { return appClientId; }
    public void setAppClientId(Long appClientId) { this.appClientId = appClientId; }
    public String getAppId() { return appId; }
    public void setAppId(String appId) { this.appId = appId; }
    public String getAppName() { return appName; }
    public void setAppName(String appName) { this.appName = appName; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getCustomerCode() { return customerCode; }
    public void setCustomerCode(String customerCode) { this.customerCode = customerCode; }
    public Long getCustomerSubscribeId() { return customerSubscribeId; }
    public void setCustomerSubscribeId(Long customerSubscribeId) { this.customerSubscribeId = customerSubscribeId; }
    public String getCustomerSubscribeCode() { return customerSubscribeCode; }
    public void setCustomerSubscribeCode(String customerSubscribeCode) { this.customerSubscribeCode = customerSubscribeCode; }
}
