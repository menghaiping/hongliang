package com.yoao.boot.auth.annotation;

import com.yoao.boot.auth.mobile.MobileAuthMode;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface AuthSystem {

    AuthSystemType[] system() default {AuthSystemType.ADMIN, AuthSystemType.MOBILE};

    String code() default "";

    String name() default "";

    boolean sign() default true;

    boolean login() default true;

    boolean timestamp() default false;

    boolean nonce() default false;

    long maxSkewSeconds() default 300L;

    MobileAuthMode[] modes() default {MobileAuthMode.TOKEN};
}