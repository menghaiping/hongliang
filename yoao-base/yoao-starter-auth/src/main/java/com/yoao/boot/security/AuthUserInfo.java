package com.yoao.boot.security;

/**
 * 用户接口。
 */
public interface AuthUserInfo {

    Long getId();

    String getAccount();

    String getUsername();

    String getPasswordHash();

    Integer getStatus();
}
