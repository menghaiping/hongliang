package com.yoao.boot.security;

import java.util.Collection;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

/**
 * 用户组件。
 */
@Getter
public class SecurityUser extends User {

    private final AuthUserInfo user;

    public SecurityUser(AuthUserInfo user, Collection<? extends GrantedAuthority> authorities) {
        super(user.getAccount(), user.getPasswordHash(), user.getStatus() != null && user.getStatus() == 1, true, true, true, authorities);
        this.user = user;
    }
}
