package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 角色菜单关联实体 */
@Data
@TableName("sys_role_menu")
@EqualsAndHashCode(callSuper = true)
public class SystemRoleMenu extends BaseEntity {

    /** 角色ID */
    @TableField("role_id")
    private Long roleId;

    /** 菜单ID */
    @TableField("menu_id")
    private Long menuId;
}
