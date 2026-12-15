package com.yoao.boot.permission.sql;

import com.yoao.boot.permission.model.DataPermissionRule;
import com.yoao.boot.permission.model.DataPermissionScope;

/** Resolves conditions supplied by the business permission resolver. */
public class DataPermissionSqlBuilder {

    /**
     * The annotation only identifies a permission item. SQL mapping belongs to
     * the business query, so values/authority scripts are consumed by its
     * placeholders instead of being appended to an assumed column.
     */
    public String buildCondition(DataPermissionRule rule, DataPermissionScope scope) {
        if (scope == null || scope.isCacheMissing() || scope.isUnrestricted()) {
            return "";
        }
        String condition = scope.getCondition();
        return condition == null ? "" : condition.trim();
    }
}
