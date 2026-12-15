package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** A named set of per-annotation data permission choices. */
@Data
@TableName("sys_data_role")
@EqualsAndHashCode(callSuper = true)
public class SystemDataRole extends BaseEntity {
    @TableField("name")
    private String name;
    @TableField("code")
    private String code;
    @TableField("status")
    private Integer status;
    @TableField("remark")
    private String remark;
}
