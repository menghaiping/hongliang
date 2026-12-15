package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("sys_menu")
@EqualsAndHashCode(callSuper = true)
public class SystemMenu extends BaseEntity {

    @TableField("parent_id")
    private Long parentId;

    @TableField("code")
    private String code;

    @TableField("name")
    private String name;

    @TableField("menu_type")
    private String menuType;

    @TableField("route_path")
    private String routePath;

    @TableField("component_path")
    private String componentPath;

    @TableField("remote_url")
    private String remoteUrl;

    @TableField("remote_target")
    private String remoteTarget;

    @TableField("icon")
    private String icon;

    @TableField("permission_code")
    private String permissionCode;

    @TableField("visible")
    private Integer visible;

    @TableField("sort_order")
    private Integer sortOrder;

    @TableField("status")
    private Integer status;
}