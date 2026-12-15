package com.yoao.boot.permission.model;

import com.yoao.boot.permission.annotation.DataPermission;
import java.util.Objects;

public class DataPermissionRule {

    private final String code;
    private final String name;
    private DataPermissionRule(DataPermission annotation) {
        this.code = annotation.code();
        this.name = annotation.name();
    }

    public static DataPermissionRule from(DataPermission annotation) {
        return new DataPermissionRule(annotation);
    }

    public String getCode() { return code; }
    public String getName() { return name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DataPermissionRule)) {
            return false;
        }
        DataPermissionRule that = (DataPermissionRule) o;
        return Objects.equals(code, that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}
