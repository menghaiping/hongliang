package com.yoao.boot.permission.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "yoao.permission")
public class DataPermissionProperties {

    /**
     * Master switch for data permission context and SQL rewriting.
     */
    private boolean enabled = true;

    /**
     * When no placeholder exists, append conditions to the outer SELECT automatically.
     */
    private boolean autoAppendEnabled = true;

    /**
     * Placeholder replaced with a prefixed condition, for example: and (...).
     */
    private String placeholder = "/*DATA_PERMISSION*/";

    /**
     * Placeholder replaced with the raw condition expression, for example: (...).
     */
    private String conditionPlaceholder = "/*DATA_PERMISSION_CONDITION*/";

    /**
     * SQL-only marker whose surrounding business expression owns the column.
     */
    private String authorityPlaceholder = "/*DATA_PERMISSION_AUTHORITY*/";

    /** Markers surrounding a complete business-owned permission predicate. */
    private String blockStartMarker = "/*DATA_PERMISSION_BLOCK_START*/";
    private String blockEndMarker = "/*DATA_PERMISSION_BLOCK_END*/";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isAutoAppendEnabled() {
        return autoAppendEnabled;
    }

    public void setAutoAppendEnabled(boolean autoAppendEnabled) {
        this.autoAppendEnabled = autoAppendEnabled;
    }

    public String getPlaceholder() {
        return placeholder;
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
    }

    public String getConditionPlaceholder() {
        return conditionPlaceholder;
    }

    public void setConditionPlaceholder(String conditionPlaceholder) {
        this.conditionPlaceholder = conditionPlaceholder;
    }

    public String getAuthorityPlaceholder() {
        return authorityPlaceholder;
    }

    public void setAuthorityPlaceholder(String authorityPlaceholder) {
        this.authorityPlaceholder = authorityPlaceholder;
    }

    public String getBlockStartMarker() {
        return blockStartMarker;
    }

    public void setBlockStartMarker(String blockStartMarker) {
        this.blockStartMarker = blockStartMarker;
    }

    public String getBlockEndMarker() {
        return blockEndMarker;
    }

    public void setBlockEndMarker(String blockEndMarker) {
        this.blockEndMarker = blockEndMarker;
    }
}
