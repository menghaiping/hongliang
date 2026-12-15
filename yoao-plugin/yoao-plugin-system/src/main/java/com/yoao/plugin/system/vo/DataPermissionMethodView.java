package com.yoao.plugin.system.vo;

import com.yoao.boot.permission.model.DataPermissionType;
import java.util.List;
import lombok.Data;

@Data
public class DataPermissionMethodView {
    private String code;
    private String name;
    private String className;
    private String methodName;
    private DataPermissionType type;
    private List<DataPermissionType> typeOptions;
}
