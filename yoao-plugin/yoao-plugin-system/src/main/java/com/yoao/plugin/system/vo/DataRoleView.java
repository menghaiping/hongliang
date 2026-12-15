package com.yoao.plugin.system.vo;

import com.yoao.boot.permission.model.DataPermissionType;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class DataRoleView {
    private Long id;
    private String name;
    private String code;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private List<DataPermissionMethodView> permissions;
}
