package com.yoao.plugin.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.system.cache.RoleCacheTask;
import com.yoao.plugin.system.dto.RoleSaveRequest;
import com.yoao.plugin.system.entity.SystemRole;
import com.yoao.plugin.system.entity.SystemUser;
import com.yoao.plugin.system.mapper.SystemRoleMapper;
import com.yoao.plugin.system.mapper.SystemUserMapper;
import com.yoao.plugin.system.vo.RoleView;
import com.yoao.plugin.system.vo.UserView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class RoleDomainService {

    @Autowired
    private SystemRoleMapper roleMapper;

    @Autowired
    private AuthorizationService authorizationService;

    @Autowired
    private SystemUserMapper userMapper;

    @Autowired
    private UserDomainService userDomainService;

    @Autowired
    private RoleCacheTask roleCacheTask;

    public PageResult<RoleView> pageRoles(long pageNum, long pageSize, String name, Integer status) {
        Page<SystemRole> page = new Page<SystemRole>(pageNum, pageSize);
        Page<SystemRole> result = roleMapper.selectPage(page, new LambdaQueryWrapper<SystemRole>()
            .eq(status != null, SystemRole::getStatus, status)
            .like(StringUtils.hasText(name), SystemRole::getName, name)
            .orderByAsc(SystemRole::getSortOrder, SystemRole::getId));
        return new PageResult<RoleView>(result.getCurrent(), result.getSize(), result.getTotal(), buildRoleViews(result.getRecords()));
    }

    public List<SystemRole> listEnabledRoles() {
        return roleMapper.selectList(new LambdaQueryWrapper<SystemRole>()
            .eq(SystemRole::getStatus, 1)
            .orderByAsc(SystemRole::getSortOrder, SystemRole::getId));
    }

    public RoleView getView(Long id) {
        SystemRole role = requireById(id);
        return buildRoleViews(Collections.singletonList(role)).get(0);
    }

    @Transactional
    public RoleView create(RoleSaveRequest request) {
        SystemRole role = new SystemRole();
        apply(role, request);
        role.setCode(CodeGenerator.ROLE.getCode());
        roleMapper.insert(role);
        roleCacheTask.cache(role);
        return getView(role.getId());
    }

    @Transactional
    public RoleView update(Long id, RoleSaveRequest request) {
        SystemRole role = requireById(id);
        apply(role, request);
        roleMapper.updateById(role);
        roleCacheTask.cache(role);
        return getView(id);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        SystemRole role = requireById(id);
        role.setStatus(status);
        roleMapper.updateById(role);
    }

    @Transactional
    public void delete(Long id) {
        requireById(id);
        List<Long> boundUserIds = new ArrayList<Long>();
        for (UserView userView : userDomainService.pageUsers(1, Integer.MAX_VALUE, null, null, null, null, null, null).getRecords()) {
            if (userView.getRoleIds() != null && userView.getRoleIds().contains(id)) {
                boundUserIds.add(userView.getId());
            }
        }
        if (!boundUserIds.isEmpty()) {
            throw new BizException("error.plugin.system.role-bound-to-users");
        }
        authorizationService.bindRoleMenus(id, Collections.<Long>emptyList());
        roleMapper.deleteById(id);
    }

    @Transactional
    public void grantMenus(Long id, List<Long> menuIds) {
        requireById(id);
        authorizationService.bindRoleMenus(id, menuIds);
    }

    public List<UserView> listUsers(Long roleId) {
        requireById(roleId);
        List<SystemUser> users = userMapper.selectList(new LambdaQueryWrapper<SystemUser>().orderByDesc(SystemUser::getId));
        List<UserView> results = new ArrayList<UserView>();
        for (SystemUser user : users) {
            List<Long> roleIds = authorizationService.listRoleIdsByUserId(user.getId());
            if (roleIds.contains(roleId)) {
                results.add(userDomainService.getView(user.getId()));
            }
        }
        return results;
    }

    private SystemRole requireById(Long id) {
        SystemRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BizException("error.plugin.system.role-not-found");
        }
        return role;
    }

    private void apply(SystemRole role, RoleSaveRequest request) {
        role.setName(request.getName());
        role.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        role.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        role.setRemark(request.getRemark());
    }

    private List<RoleView> buildRoleViews(List<SystemRole> roles) {
        List<RoleView> views = new ArrayList<RoleView>();
        for (SystemRole role : roles) {
            RoleView view = new RoleView();
            view.setId(role.getId());
            view.setName(role.getName());
            view.setCode(role.getCode());
            view.setSortOrder(role.getSortOrder());
            view.setStatus(role.getStatus());
            view.setRemark(role.getRemark());
            view.setCreateTime(role.getCreateTime());
            view.setMenuIds(authorizationService.listMenuIdsByRoleId(role.getId()));
            views.add(view);
        }
        return views;
    }
}
