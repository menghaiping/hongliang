package com.yoao.boot.permission.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DataPermissionScope {

    private final boolean cacheMissing;
    private final boolean unrestricted;
    private final List<Object> values;
    private final DataPermissionMatch match;
    private final String condition;
    private final String authoritySql;

    private DataPermissionScope(boolean cacheMissing, List<Object> values) {
        this(cacheMissing, values, null);
    }

    private DataPermissionScope(boolean cacheMissing, List<Object> values, DataPermissionMatch match) {
        this(cacheMissing, values, match, false, null, null);
    }

    private DataPermissionScope(boolean cacheMissing, List<Object> values, DataPermissionMatch match, boolean unrestricted) {
        this(cacheMissing, values, match, unrestricted, null, null);
    }

    private DataPermissionScope(boolean cacheMissing, List<Object> values, DataPermissionMatch match,
                                boolean unrestricted, String condition) {
        this(cacheMissing, values, match, unrestricted, condition, null);
    }

    private DataPermissionScope(boolean cacheMissing, List<Object> values, DataPermissionMatch match,
                                boolean unrestricted, String condition, String authoritySql) {
        this.cacheMissing = cacheMissing;
        this.unrestricted = unrestricted;
        this.values = values == null ? Collections.<Object>emptyList() : Collections.unmodifiableList(new ArrayList<Object>(values));
        this.match = match;
        this.condition = condition;
        this.authoritySql = authoritySql;
    }

    public static DataPermissionScope cacheMissing() {
        return new DataPermissionScope(true, Collections.emptyList());
    }

    /** No SQL condition is required for the current scope. */
    public static DataPermissionScope unrestricted() {
        return new DataPermissionScope(false, Collections.emptyList(), null, true);
    }

    /**
     * Creates a scope whose SQL is supplied by the business resolver. This is
     * useful when the business table uses a custom ownership relation; the
     * permission module must not assume a column such as create_by.
     */
    public static DataPermissionScope condition(String condition) {
        return new DataPermissionScope(false, Collections.emptyList(), null, false, condition);
    }

    public static DataPermissionScope script(String sql) {
        return condition(sql);
    }

    /** SQL fragment for a business-owned IN/EXISTS expression. */
    public static DataPermissionScope authoritySql(String sql) {
        return new DataPermissionScope(false, Collections.<Object>emptyList(), null, false, null, sql);
    }

    public static DataPermissionScope of(List<Object> values, DataPermissionMatch match, String authoritySql) {
        return new DataPermissionScope(false, values, match, false, null, authoritySql);
    }

    public static DataPermissionScope empty() {
        return new DataPermissionScope(false, Collections.emptyList());
    }

    public static DataPermissionScope of(List<Object> values) {
        return new DataPermissionScope(false, values);
    }

    public static DataPermissionScope of(List<Object> values, DataPermissionMatch match) {
        return new DataPermissionScope(false, values, match);
    }

    public boolean isCacheMissing() { return cacheMissing; }
    public boolean isUnrestricted() { return unrestricted; }
    public List<Object> getValues() { return values; }
    public DataPermissionMatch getMatch() { return match; }
    public String getCondition() { return condition; }
    /**
     * SQL subquery containing allowed user identifiers. Business SQL may use
     * it with the {@code DATA_PERMISSION_AUTHORITY} marker and choose its own
     * ownership column.
     */
    public String getAuthoritySql() { return authoritySql; }
    public boolean hasValues() { return !values.isEmpty(); }
}
