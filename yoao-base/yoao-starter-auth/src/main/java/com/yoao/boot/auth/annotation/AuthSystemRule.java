package com.yoao.boot.auth.annotation;

import com.yoao.boot.auth.mobile.MobileAuthMode;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

public final class AuthSystemRule {

    private final Set<AuthSystemType> systems;
    private final String code;
    private final String name;
    private final boolean sign;
    private final boolean login;
    private final boolean timestamp;
    private final boolean nonce;
    private final long maxSkewSeconds;
    private final MobileAuthMode[] modes;

    private AuthSystemRule(Set<AuthSystemType> systems,
                           String code,
                           String name,
                           boolean sign,
                           boolean login,
                           boolean timestamp,
                           boolean nonce,
                           long maxSkewSeconds,
                           MobileAuthMode[] modes) {
        this.systems = systems;
        this.code = code;
        this.name = name;
        this.sign = sign;
        this.login = login;
        this.timestamp = timestamp;
        this.nonce = nonce;
        this.maxSkewSeconds = maxSkewSeconds;
        this.modes = modes;
    }

    public static AuthSystemRule from(AuthSystem authSystem) {
        return new AuthSystemRule(
            resolveSystems(authSystem.system(), AuthSystemType.ADMIN),
            authSystem.code(),
            authSystem.name(),
            authSystem.sign(),
            authSystem.login(),
            authSystem.timestamp(),
            authSystem.nonce(),
            authSystem.maxSkewSeconds(),
            resolveModes(authSystem.modes())
        );
    }

    public static AuthSystemRule defaultFor(AuthSystemType system) {
        return new AuthSystemRule(
            EnumSet.of(system == null ? AuthSystemType.ADMIN : system),
            "",
            "",
            true,
            true,
            true,
            false,
            300L,
            new MobileAuthMode[] {MobileAuthMode.TOKEN}
        );
    }

    public boolean supports(AuthSystemType system) {
        return systems.contains(system);
    }

    public Set<AuthSystemType> getSystems() {
        return systems;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public boolean isSign() {
        return sign;
    }

    public boolean isLogin() {
        return login;
    }

    public boolean isTimestamp() {
        return timestamp;
    }

    public boolean isNonce() {
        return nonce;
    }

    public long getMaxSkewSeconds() {
        return maxSkewSeconds;
    }

    public MobileAuthMode[] getModes() {
        return modes;
    }

    private static Set<AuthSystemType> resolveSystems(AuthSystemType[] systems, AuthSystemType fallback) {
        if (systems == null || systems.length == 0) {
            return EnumSet.of(fallback);
        }
        return EnumSet.copyOf(Arrays.asList(systems));
    }

    private static MobileAuthMode[] resolveModes(MobileAuthMode[] modes) {
        if (modes == null || modes.length == 0) {
            return new MobileAuthMode[] {MobileAuthMode.TOKEN};
        }
        return modes;
    }
}