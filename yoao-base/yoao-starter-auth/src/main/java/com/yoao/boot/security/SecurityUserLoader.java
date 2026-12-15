package com.yoao.boot.security;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

/**
 * 用户接口。
 */
public interface SecurityUserLoader extends UserDetailsService {

    @Override
    SecurityUser loadUserByUsername(String username) throws UsernameNotFoundException;

    default SecurityUser loadUserById(Long userId) throws UsernameNotFoundException {
        return loadUserByUsername(String.valueOf(userId));
    }
}
