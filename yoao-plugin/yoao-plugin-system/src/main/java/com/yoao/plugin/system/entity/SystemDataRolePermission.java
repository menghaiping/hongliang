package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.boot.permission.model.DataPermissionType;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("sys_data_role_permission")
@EqualsAndHashCode(callSuper = true)
public class SystemDataRolePermission extends BaseEntity {
    @TableField("data_role_id")
    private Long dataRoleId;
    @TableField("permission_code")
    private String permissionCode;
    @TableField("permission_type")
    private DataPermissionType permissionType;
}
