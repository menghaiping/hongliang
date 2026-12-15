package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 应用客户端权限关联实体 */
@Data
@TableName("sys_app_client_permission")
@EqualsAndHashCode(callSuper = true)
public class SystemAppClientPermission extends BaseEntity {

    /** 应用客户端ID */
    @TableField("app_client_id")
    private Long appClientId;

    /** 权限编码 */
    @TableField("permission_code")
    private String permissionCode;
}
