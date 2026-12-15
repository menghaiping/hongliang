package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 组织实体。
 */
@Data
@TableName("sys_org")
@EqualsAndHashCode(callSuper = true)
public class SystemOrg extends BaseEntity {

    /**
     * 父级ID。
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 编码。
     */
    @TableField("code")
    private String code;

    /**
     * 组织树节点路径。
     */
    @TableField("tree_node")
    private String treeNode;

    /**
     * 名称。
     */
    @TableField("name")
    private String name;

    /**
     * 排序值。
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 状态。
     */
    @TableField("status")
    private Integer status;

    /**
     * 备注。
     */
    @TableField("remark")
    private String remark;

    /**
     * 省。
     */
    @TableField("province")
    private String province;

    /**
     * 市。
     */
    @TableField("city")
    private String city;

    /**
     * 区。
     */
    @TableField("district")
    private String district;

    /**
     * 详细地址。
     */
    @TableField("detail_address")
    private String detailAddress;

    /**
     * 经纬度，格式为“纬度, 经度”。
     */
    @TableField("coordinates")
    private String coordinates;
    /**
     * 是否是校区
     */
    @TableField("is_campus")
    private String isCampus;
}
