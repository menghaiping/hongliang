package com.yoao.boot.permission.model;

public enum DataPermissionType {
    /** Do not restrict the query. */
    ALL,
    /** Users in the current user's team/organization. */
    TEAM,
    /** Current user's tree_node prefix, including the user and descendants. */
    USER_TREE,
    SELF
}
