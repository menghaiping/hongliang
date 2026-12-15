package com.yoao.boot.auth.annotation;

public enum AuthSystemType {

    ADMIN("admin"),

    MOBILE("mobile");

    private final String code;

    AuthSystemType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}