package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("sys_user_org")
@EqualsAndHashCode(callSuper = true)
public class SystemUserOrg extends BaseEntity {

    @TableField("user_id")
    private Long userId;

    @TableField("org_id")
    private Long orgId;
}