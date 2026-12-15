package com.yoao.plugin.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.permission.model.DataPermissionType;
import com.yoao.plugin.system.dto.DataRoleSaveRequest;
import com.yoao.plugin.system.entity.SystemDataRole;
import com.yoao.plugin.system.entity.SystemDataRolePermission;
import com.yoao.plugin.system.mapper.SystemDataRoleMapper;
import com.yoao.plugin.system.mapper.SystemDataRolePermissionMapper;
import com.yoao.plugin.system.mapper.SystemUserMapper;
import com.yoao.plugin.system.entity.SystemUser;
import com.yoao.plugin.system.vo.DataPermissionMethodView;
import com.yoao.plugin.system.vo.DataRoleView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class DataRoleDomainService {
    private static final DataPermissionType DEFAULT_TYPE = DataPermissionType.USER_TREE;

    @Autowired
    private SystemDataRoleMapper roleMapper;
    @Autowired
    private SystemDataRolePermissionMapper permissionMapper;
    @Autowired
    private DataPermissionCatalogService catalogService;
    @Autowired
    private SystemUserMapper userMapper;

    public DataPermissionType resolvePermissionType(Long roleId, String permissionCode) {
        if (roleId == null || !StringUtils.hasText(permissionCode)) {
            return DEFAULT_TYPE;
        }
        SystemDataRole role = roleMapper.selectOne(new LambdaQueryWrapper<SystemDataRole>()
            .eq(SystemDataRole::getId, roleId).eq(SystemDataRole::getStatus, 1).last("limit 1"));
        if (role == null) {
            return DEFAULT_TYPE;
        }
        SystemDataRolePermission permission = permissionMapper.selectOne(new LambdaQueryWrapper<SystemDataRolePermission>()
            .eq(SystemDataRolePermission::getDataRoleId, roleId)
            .eq(SystemDataRolePermission::getPermissionCode, permissionCode)
            .last("limit 1"));
        return permission == null || permission.getPermissionType() == null
            ? DEFAULT_TYPE : permission.getPermissionType();
    }

    public String getName(Long id) {
        if (id == null) return null;
        SystemDataRole role = roleMapper.selectById(id);
        return role == null ? null : role.getName();
    }

    public boolean exists(Long id) {
        return id != null && roleMapper.selectById(id) != null;
    }

    public List<SystemDataRole> listEnabled() {
        return roleMapper.selectList(new LambdaQueryWrapper<SystemDataRole>()
            .eq(SystemDataRole::getStatus, 1).orderByAsc(SystemDataRole::getId));
    }

    public PageResult<DataRoleView> page(long pageNum, long pageSize, String name, Integer status) {
        Page<SystemDataRole> page = new Page<SystemDataRole>(pageNum, pageSize);
        Page<SystemDataRole> result = roleMapper.selectPage(page, new LambdaQueryWrapper<SystemDataRole>()
            .like(StringUtils.hasText(name), SystemDataRole::getName, name)
            .eq(status != null, SystemDataRole::getStatus, status)
            .orderByAsc(SystemDataRole::getId));
        return new PageResult<DataRoleView>(result.getCurrent(), result.getSize(), result.getTotal(),
            result.getRecords().stream().map(this::toView).collect(Collectors.toList()));
    }

    public DataRoleView getView(Long id) {
        return toView(require(id));
    }

    @Transactional
    public DataRoleView create(DataRoleSaveRequest request) {
        SystemDataRole role = new SystemDataRole();
        role.setName(request.getName().trim());
        role.setCode(CodeGenerator.DATA_ROLE.getSeqShortCode());
        role.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        role.setRemark(request.getRemark());
        ensureCodeUnique(role.getCode(), null);
        roleMapper.insert(role);
        savePermissions(role.getId(), request.getPermissions());
        return getView(role.getId());
    }

    @Transactional
    public DataRoleView update(Long id, DataRoleSaveRequest request) {
        SystemDataRole role = require(id);
        role.setName(request.getName().trim());
        role.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        role.setRemark(request.getRemark());
        ensureCodeUnique(role.getCode(), id);
        roleMapper.updateById(role);
        savePermissions(id, request.getPermissions());
        return getView(id);
    }

    @Transactional
    public void delete(Long id) {
        require(id);
        Long userCount = userMapper.selectCount(new LambdaQueryWrapper<SystemUser>()
            .eq(SystemUser::getDataRoleId, id));
        if (userCount != null && userCount.longValue() > 0L) {
            throw new BizException("error.plugin.system.data-role-bound-to-users");
        }
        roleMapper.deleteById(id);
        permissionMapper.delete(new LambdaQueryWrapper<SystemDataRolePermission>()
            .eq(SystemDataRolePermission::getDataRoleId, id));
    }

    private void savePermissions(Long roleId, List<DataRoleSaveRequest.PermissionItem> items) {
        permissionMapper.delete(new LambdaQueryWrapper<SystemDataRolePermission>()
            .eq(SystemDataRolePermission::getDataRoleId, roleId));
        if (items == null) return;
        Map<String, DataPermissionMethodView> catalog = catalogService.listMethods().stream()
            .collect(Collectors.toMap(DataPermissionMethodView::getCode, item -> item, (a, b) -> a, LinkedHashMap::new));
        for (DataRoleSaveRequest.PermissionItem item : items) {
            if (!catalog.containsKey(item.getCode())) continue;
            SystemDataRolePermission permission = new SystemDataRolePermission();
            permission.setDataRoleId(roleId);
            permission.setPermissionCode(item.getCode());
            permission.setPermissionType(item.getType() == null ? DEFAULT_TYPE : item.getType());
            permissionMapper.insert(permission);
        }
    }

    private DataRoleView toView(SystemDataRole role) {
        DataRoleView view = new DataRoleView();
        view.setId(role.getId()); view.setName(role.getName()); view.setCode(role.getCode());
        view.setStatus(role.getStatus()); view.setRemark(role.getRemark()); view.setCreateTime(role.getCreateTime());
        Map<String, DataPermissionType> configured = permissionMapper.selectList(new LambdaQueryWrapper<SystemDataRolePermission>()
            .eq(SystemDataRolePermission::getDataRoleId, role.getId())).stream()
            .collect(Collectors.toMap(SystemDataRolePermission::getPermissionCode, SystemDataRolePermission::getPermissionType, (a,b) -> a));
        List<DataPermissionMethodView> permissions = new ArrayList<DataPermissionMethodView>();
        for (DataPermissionMethodView method : catalogService.listMethods()) {
            DataPermissionMethodView copy = new DataPermissionMethodView();
            copy.setCode(method.getCode()); copy.setName(method.getName()); copy.setClassName(method.getClassName()); copy.setMethodName(method.getMethodName());
            copy.setType(configured.getOrDefault(method.getCode(), DEFAULT_TYPE));
            copy.setTypeOptions(List.of(DataPermissionType.SELF, DataPermissionType.USER_TREE, DataPermissionType.TEAM, DataPermissionType.ALL));
            permissions.add(copy);
        }
        view.setPermissions(permissions);
        return view;
    }

    private SystemDataRole require(Long id) {
        SystemDataRole role = roleMapper.selectById(id);
        if (role == null) throw new BizException("error.plugin.system.data-role-not-found");
        return role;
    }
    private void ensureCodeUnique(String code, Long id) {
        SystemDataRole found = roleMapper.selectOne(new LambdaQueryWrapper<SystemDataRole>().eq(SystemDataRole::getCode, code).last("limit 1"));
        if (found != null && !found.getId().equals(id)) throw new BizException("error.plugin.system.data-role-code-exists");
    }
}
