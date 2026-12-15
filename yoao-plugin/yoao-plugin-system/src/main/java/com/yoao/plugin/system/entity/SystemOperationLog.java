package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 操作日志实体 */
@Data
@TableName("sys_operation_log")
@EqualsAndHashCode(callSuper = true)
public class SystemOperationLog extends BaseEntity {

    /** 用户ID */
    @TableField("user_id")
    private Long userId;

    /** 用户名 */
    @TableField("username")
    private String username;

    /** 模块 */
    @TableField("module")
    private String module;

    /** 操作动作 */
    @TableField("action")
    private String action;

    /** 业务标识 */
    @TableField("business_key")
    private String businessKey;

    /** 详情 */
    @TableField("detail")
    private String detail;
}
