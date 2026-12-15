package com.yoao.plugin.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yoao.boot.cache.PermissionCacheService;
import com.yoao.plugin.system.entity.SystemMenu;
import com.yoao.plugin.system.entity.SystemRole;
import com.yoao.plugin.system.entity.SystemUser;
import com.yoao.plugin.system.entity.SystemRoleMenu;
import com.yoao.plugin.system.entity.SystemUserRole;
import com.yoao.plugin.system.mapper.SystemMenuMapper;
import com.yoao.plugin.system.mapper.SystemRoleMapper;
import com.yoao.plugin.system.mapper.SystemRoleMenuMapper;
import com.yoao.plugin.system.mapper.SystemUserMapper;
import com.yoao.plugin.system.mapper.SystemUserRoleMapper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

/**
 * authorization服务。
 */
@Service
public class AuthorizationService {

    @Autowired
    private SystemUserRoleMapper userRoleMapper;

    @Autowired
    private SystemRoleMapper roleMapper;

    @Autowired
    private SystemRoleMenuMapper roleMenuMapper;

    @Autowired
    private SystemMenuMapper menuMapper;

    @Autowired
    private SystemUserMapper userMapper;

    @Autowired
    private PermissionCacheService permissionCacheService;

    /**
     * 查询。
     */
    public List<Long> listRoleIdsByUserId(Long userId) {
        List<SystemUserRole> relations = userRoleMapper.selectList(new LambdaQueryWrapper<SystemUserRole>()
            .eq(SystemUserRole::getUserId, userId));
        if (relations.isEmpty()) {
            return Collections.emptyList();
        }
        return relations.stream().map(SystemUserRole::getRoleId).collect(Collectors.toList());
    }

    /**
     * 查询。
     */
    public List<SystemRole> listRolesByUserId(Long userId) {
        SystemUser user = userMapper.selectById(userId);
        if (user == null) {
            return Collections.emptyList();
        }
        List<Long> roleIds = listRoleIdsByUserId(userId);
        if (roleIds.isEmpty()) {
            return Collections.emptyList();
        }
        return roleMapper.selectList(new LambdaQueryWrapper<SystemRole>()
            .in(SystemRole::getId, roleIds)
            .eq(SystemRole::getStatus, 1)
            .orderByAsc(SystemRole::getSortOrder, SystemRole::getId));
    }

    /**
     * 查询。
     */
    public List<Long> listUserIdsByRoleId(Long roleId) {
        List<SystemUserRole> relations = userRoleMapper.selectList(new LambdaQueryWrapper<SystemUserRole>()
            .eq(SystemUserRole::getRoleId, roleId));
        if (relations.isEmpty()) {
            return Collections.emptyList();
        }
        return relations.stream().map(SystemUserRole::getUserId).distinct().collect(Collectors.toList());
    }

    /**
     * 查询。
     */
    public List<Long> listMenuIdsByRoleId(Long roleId) {
        List<SystemRoleMenu> relations = roleMenuMapper.selectList(new LambdaQueryWrapper<SystemRoleMenu>()
            .eq(SystemRoleMenu::getRoleId, roleId));
        if (relations.isEmpty()) {
            return Collections.emptyList();
        }
        return relations.stream().map(SystemRoleMenu::getMenuId).collect(Collectors.toList());
    }

    /**
     * 查询。
     */
    public List<SystemMenu> listMenusByUserId(Long userId) {
        SystemUser user = userMapper.selectById(userId);
        if (user == null) {
            return Collections.emptyList();
        }
        List<SystemRole> roles = listRolesByUserId(userId);
        if (CollectionUtils.isEmpty(roles)) {
            return Collections.emptyList();
        }
        List<SystemRoleMenu> relations = roleMenuMapper.selectList(new LambdaQueryWrapper<SystemRoleMenu>()
            .in(SystemRoleMenu::getRoleId, roles.stream().map(SystemRole::getId).collect(Collectors.toSet())));
        if (relations.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> menuIds = relations.stream().map(SystemRoleMenu::getMenuId).collect(Collectors.toCollection(LinkedHashSet::new));
        return menuMapper.selectList(new LambdaQueryWrapper<SystemMenu>()
            .in(SystemMenu::getId, menuIds)
            .eq(SystemMenu::getStatus, 1)
            .orderByAsc(SystemMenu::getSortOrder, SystemMenu::getId));
    }

    /**
     * 查询。
     */
    public List<String> listPermissionCodesByUserId(Long userId) {
        List<String> cached = permissionCacheService.getUserPermissions(userId);
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }
        List<String> permissions = listMenusByUserId(userId).stream()
            .map(SystemMenu::getPermissionCode)
            .filter(value -> value != null && !value.trim().isEmpty())
            .distinct()
            .collect(Collectors.toList());
        permissionCacheService.cacheUserPermissions(userId, permissions);
        return permissions;
    }

    /**
     * 绑定用户roles。
     */
    @Transactional
    public void bindUserRoles(Long userId, List<Long> roleIds) {
        userRoleMapper.delete(new LambdaQueryWrapper<SystemUserRole>().eq(SystemUserRole::getUserId, userId));
        if (CollectionUtils.isEmpty(roleIds)) {
            permissionCacheService.evictUserPermissions(userId);
            return;
        }
        List<SystemUserRole> relations = new ArrayList<SystemUserRole>();
        for (Long roleId : roleIds) {
            SystemUserRole relation = new SystemUserRole();
            relation.setUserId(userId);
            relation.setRoleId(roleId);
            relations.add(relation);
        }
        for (SystemUserRole relation : relations) {
            userRoleMapper.insert(relation);
        }
        permissionCacheService.evictUserPermissions(userId);
    }

    /**
     * 绑定角色menus。
     */
    @Transactional
    public void bindRoleMenus(Long roleId, List<Long> menuIds) {
        roleMenuMapper.delete(new LambdaQueryWrapper<SystemRoleMenu>().eq(SystemRoleMenu::getRoleId, roleId));
        if (CollectionUtils.isEmpty(menuIds)) {
            evictPermissionsByRoleId(roleId);
            return;
        }
        for (Long menuId : menuIds) {
            SystemRoleMenu relation = new SystemRoleMenu();
            relation.setRoleId(roleId);
            relation.setMenuId(menuId);
            roleMenuMapper.insert(relation);
        }
        evictPermissionsByRoleId(roleId);
    }

    /**
     * 清除permissionsby角色ID。
     */
    public void evictPermissionsByRoleId(Long roleId) {
        for (Long userId : listUserIdsByRoleId(roleId)) {
            permissionCacheService.evictUserPermissions(userId);
        }
    }
}
