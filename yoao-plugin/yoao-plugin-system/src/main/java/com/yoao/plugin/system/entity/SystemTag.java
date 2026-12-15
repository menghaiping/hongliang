package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 标签实体。
 */
@Data
@TableName("sys_tag")
@EqualsAndHashCode(callSuper = true)
public class SystemTag extends BaseEntity {

    /** 编码。 */
    @TableField("code")
    private String code;

    /** 标签值。 */
    @TableField("tag_value")
    private String tagValue;

    /** 标签统计。 */
    @TableField("tag_cnt")
    private Long tagCnt;

    /** 标签归属类型，系统标签、自定义标签。 */
    @TableField("tag_sys_type")
    private String tagSysType;

    /** 标签动静类型（静态、动态）。 */
    @TableField("tag_mode_type")
    private String tagModeType;

    /** 标签说明。 */
    @TableField("description")
    private String description;

    /** 状态。 */
    @TableField("status")
    private String status;

    /** 归属类目。 */
    @TableField("belong_category")
    private String belongCategory;

    /** 标签颜色（十六进制色值）。 */
    @TableField("tag_color")
    private String tagColor;
}
