package com.yoao.boot.security;

import java.util.Map;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
@Primary
public class SecurityUserLoaderBridge implements SecurityUserLoader, ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public SecurityUser loadUserByUsername(String username) throws UsernameNotFoundException {
        return resolveDelegate().loadUserByUsername(username);
    }

    @Override
    public SecurityUser loadUserById(Long userId) throws UsernameNotFoundException {
        return resolveDelegate().loadUserById(userId);
    }

    private SecurityUserLoader resolveDelegate() {
        if (applicationContext == null) {
            throw new UsernameNotFoundException("Security user loader is not initialized");
        }
        Map<String, SecurityUserLoader> loaders = applicationContext.getBeansOfType(SecurityUserLoader.class);
        for (SecurityUserLoader loader : loaders.values()) {
            if (loader != this) {
                return loader;
            }
        }
        throw new UsernameNotFoundException("Security user loader plugin is not loaded");
    }
}