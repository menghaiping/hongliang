package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 数据字典实体 */
@Data
@TableName("sys_dict")
@EqualsAndHashCode(callSuper = true)
public class SystemDict extends BaseEntity {

    /** 编码 */
    @TableField("code")
    private String code;

    /** 父级编码 */
    @TableField("parent_code")
    private String parentCode;

    /** 名称 */
    @TableField("name")
    private String name;

    /** 值 */
    @TableField("value")
    private String value;

    /** 排序号 */
    @TableField("sort_order")
    private Integer sortOrder;

    /** 状态 */
    @TableField("status")
    private Integer status;

    /** 是否默认 */
    @TableField("is_default")
    private Integer defaultFlag;

    /** 样式类 */
    @TableField("css_class")
    private String cssClass;

    /** 备注 */
    @TableField("remark")
    private String remark;
}
