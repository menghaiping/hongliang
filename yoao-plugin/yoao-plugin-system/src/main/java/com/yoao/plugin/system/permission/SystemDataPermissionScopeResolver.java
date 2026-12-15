package com.yoao.plugin.system.permission;

import com.yoao.boot.auth.CurrentLoginUser;
import com.yoao.boot.permission.model.DataPermissionScope;
import com.yoao.boot.permission.model.DataPermissionScopeRequest;
import com.yoao.boot.permission.model.DataPermissionRule;
import com.yoao.boot.permission.model.DataPermissionMatch;
import com.yoao.boot.permission.model.DataPermissionType;
import com.yoao.boot.permission.resolver.DataPermissionScopeResolver;
import com.yoao.plugin.system.cache.OrgCacheTask;
import com.yoao.plugin.system.entity.SystemOrg;
import com.yoao.plugin.system.entity.SystemUser;
import com.yoao.plugin.system.service.UserDomainService;
import com.yoao.plugin.system.service.DataRoleDomainService;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class SystemDataPermissionScopeResolver implements DataPermissionScopeResolver {

    private final UserDomainService userDomainService;
    private final OrgCacheTask orgCacheTask;
    private final DataRoleDomainService dataRoleDomainService;

    public SystemDataPermissionScopeResolver(UserDomainService userDomainService, OrgCacheTask orgCacheTask,
                                             DataRoleDomainService dataRoleDomainService) {
        this.userDomainService = userDomainService;
        this.orgCacheTask = orgCacheTask;
        this.dataRoleDomainService = dataRoleDomainService;
    }

    @Override
    public DataPermissionScope resolve(DataPermissionScopeRequest request) {
        if (request == null || request.getRule() == null || request.getUser() == null) {
            return DataPermissionScope.cacheMissing();
        }
        // The annotation only enables data permission. The effective scope is
        // always read from the current user's configuration.
        SystemUser currentUser = resolveCurrentUser(request.getUser());
        if (currentUser == null) {
            return DataPermissionScope.cacheMissing();
        }
        DataPermissionType type = dataRoleDomainService.resolvePermissionType(
            currentUser.getDataRoleId(), request.getRule().getCode());
        if (DataPermissionType.ALL == type) {
            return DataPermissionScope.unrestricted();
        }
        if (DataPermissionType.SELF == type) {
            return resolveSelf(request.getUser(), request.getRule());
        }
        if (DataPermissionType.TEAM == type) {
            return resolveTeam(request.getUser());
        }
        if (DataPermissionType.USER_TREE == type) {
            return resolveUserTree(request.getUser());
        }
        return DataPermissionScope.cacheMissing();
    }

    private DataPermissionScope resolveSelf(CurrentLoginUser user, DataPermissionRule rule) {
        if (user.getUserId() == null) {
            return DataPermissionScope.cacheMissing();
        }
        SystemUser currentUser = resolveCurrentUser(user);
        if (currentUser == null) {
            return DataPermissionScope.cacheMissing();
        }
        // Business ownership columns are matched against the stable user
        // code, never the internal numeric id.
        Object value = currentUser.getCode();
        if (value == null) {
            return DataPermissionScope.cacheMissing();
        }
        String authoritySql = "select code from sys_user where id = " + user.getUserId()
            + " and deleted = 0";
        return DataPermissionScope.of(Collections.<Object>singletonList(value),
            DataPermissionMatch.EQ, authoritySql);
    }

    private DataPermissionScope resolveTeam(CurrentLoginUser user) {
        List<SystemOrg> orgs = resolvePrimaryOrg(user);
        if (orgs == null || orgs.isEmpty()) {
            return DataPermissionScope.cacheMissing();
        }
        List<String> treeNodeList = orgs.stream().map(item -> {
            if (item != null && StringUtils.isNotBlank(item.getTreeNode())) {
                return item.getTreeNode();
            }
            return item == null ? null : orgCacheTask.getOrgTreeNodeById(item.getId());
        }).toList();
        if(treeNodeList.stream().noneMatch(StringUtils::isNotBlank)) {
            return DataPermissionScope.cacheMissing();
        }

        List<String> paths = treeNodeList.stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        // Team scope is based on organization membership, not the user's
        // reporting tree: user -> user_org -> org.tree_node.
        String authoritySql = "select distinct su.code from sys_user su "
            + "inner join sys_user_org suo on suo.user_id = su.id and suo.deleted = 0 "
            + "inner join sys_org so on so.id = suo.org_id and so.deleted = 0 "
            + "where su.deleted = 0 and (" + paths.stream()
                .map(path -> "so.tree_node like '" + escapeSql(normalizeTreeNode(path)) + "%'")
                .collect(Collectors.joining(" or ")) + ")";
        return DataPermissionScope.of(new java.util.ArrayList<Object>(paths),
            DataPermissionMatch.TREE_PREFIX, authoritySql);
    }

    /**
     * Resolves the current user's tree path. The SQL builder expands this
     * value as a prefix, so the current user and every descendant are visible.
     */
    private DataPermissionScope resolveUserTree(CurrentLoginUser user) {
        if (user.getUserId() == null) {
            return DataPermissionScope.cacheMissing();
        }
        SystemUser currentUser = resolveCurrentUser(user);
        if (currentUser == null || !hasText(currentUser.getTreeNode())) {
            return DataPermissionScope.cacheMissing();
        }
        String path = normalizeTreeNode(currentUser.getTreeNode());
        String authoritySql = "select code from sys_user where deleted = 0 and tree_node like '"
            + escapeSql(path) + "%'";
        return DataPermissionScope.of(Collections.<Object>singletonList(path),
            DataPermissionMatch.TREE_PREFIX, authoritySql);
    }

    private SystemUser resolveCurrentUser(CurrentLoginUser user) {
        return user == null || user.getUserId() == null
            ? null
            : userDomainService.getByIdForDataPermission(user.getUserId());
    }

    private List<SystemOrg> resolvePrimaryOrg(CurrentLoginUser user) {
        if (user.getUserId() == null) {
            return null;
        }
        List<SystemOrg> orgs = userDomainService.listOrgsByUserId(user.getUserId());
        return orgs == null || orgs.isEmpty() ? null : orgs;
    }

    private String normalizeTreeNode(String treeNode) {
        String trimmed = treeNode.trim();
        return trimmed.endsWith(".") ? trimmed : trimmed + ".";
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String escapeSql(String value) {
        return value == null ? "" : value.replace("'", "''");
    }
}
