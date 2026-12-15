package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统配置项实体。
 */
@Data
@TableName("sys_config_item")
@EqualsAndHashCode(callSuper = true)
public class SystemConfigItem extends BaseEntity {

    /**
     * 配置键。
     */
    @TableField("config_key")
    private String configKey;

    /**
     * 编码。
     */
    @TableField("code")
    private String code;

    /**
     * 配置名称。
     */
    @TableField("config_name")
    private String configName;

    /**
     * 配置值。
     */
    @TableField("config_value")
    private String configValue;

    /**
     * 值类型。
     */
    @TableField("value_type")
    private String valueType;

    /**
     * 状态。
     */
    @TableField("status")
    private Integer status;

    /**
     * 是否热刷新。
     */
    @TableField("is_hot_refresh")
    private Integer hotRefresh;

    /**
     * 备注。
     */
    @TableField("remark")
    private String remark;
}
