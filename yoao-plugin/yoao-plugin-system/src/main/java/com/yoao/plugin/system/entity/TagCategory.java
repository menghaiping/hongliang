package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 标签类目实体。
 */
@Data
@TableName("sys_tag_category")
@EqualsAndHashCode(callSuper = true)
public class TagCategory extends BaseEntity {

    /** 父编码。 */
    @TableField("parent_code")
    private String parentCode;

    /** 编码。 */
    @TableField("code")
    private String code;

    /** 排序。 */
    @TableField("sort_order")
    private Integer sortOrder;

    /** 状态。 */
    @TableField("status")
    private String status;

    /** 树节点路径。 */
    @TableField("tree_node")
    private String treeNode;

    /** 名称。 */
    @TableField("name")
    private String name;
}
