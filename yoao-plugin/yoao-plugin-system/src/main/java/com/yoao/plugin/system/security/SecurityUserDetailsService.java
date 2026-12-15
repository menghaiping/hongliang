package com.yoao.plugin.system.security;

import com.yoao.boot.exception.BizException;
import com.yoao.boot.security.SecurityUser;
import com.yoao.boot.security.SecurityUserLoader;
import com.yoao.plugin.system.entity.SystemMenu;
import com.yoao.plugin.system.entity.SystemOrg;
import com.yoao.plugin.system.entity.SystemRole;
import com.yoao.plugin.system.entity.SystemUser;
import com.yoao.plugin.system.service.AuthorizationService;
import com.yoao.plugin.system.service.UserDomainService;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class SecurityUserDetailsService implements SecurityUserLoader {

    @Autowired
    private UserDomainService userDomainService;

    @Autowired
    private AuthorizationService authorizationService;

    @Override
    public SecurityUser loadUserByUsername(String account) throws UsernameNotFoundException {
        SystemUser user = userDomainService.getByAccount(account);
        return buildSecurityUser(user);
    }

    @Override
    public SecurityUser loadUserById(Long userId) throws UsernameNotFoundException {
        SystemUser user = userDomainService.getById(userId);
        return buildSecurityUser(user);
    }

    private SecurityUser buildSecurityUser(SystemUser user) throws UsernameNotFoundException {
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException("error.plugin.system.account-disabled");
        }
//        List<SystemOrg> orgs = userDomainService.listOrgsByUserId(user.getId());
//        boolean hasEnabledOrg = false;
//        for (SystemOrg org : orgs) {
//            if (org.getStatus() != null && org.getStatus() == 1) {
//                hasEnabledOrg = true;
//                break;
//            }
//        }
//        if (!hasEnabledOrg) {
//            throw new BizException("error.plugin.system.organization-disabled");
//        }

        List<SystemRole> roles = authorizationService.listRolesByUserId(user.getId());
        List<SystemMenu> menus = authorizationService.listMenusByUserId(user.getId());
        Set<SimpleGrantedAuthority> authorities = new HashSet<SimpleGrantedAuthority>();
        for (SystemRole role : roles) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getCode()));
        }
        for (SystemMenu menu : menus) {
            if (menu.getPermissionCode() != null && !menu.getPermissionCode().trim().isEmpty()) {
                authorities.add(new SimpleGrantedAuthority(menu.getPermissionCode()));
            }
        }
        return new SecurityUser(user, authorities);
    }
}