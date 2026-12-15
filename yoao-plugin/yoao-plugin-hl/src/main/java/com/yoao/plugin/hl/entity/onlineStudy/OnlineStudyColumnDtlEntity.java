package com.yoao.plugin.hl.entity.onlineStudy;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author cc
 * @description:
 * @date 2026/9/10 16:09
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_online_study_column_dtl")
@Tag(name = "OnlineStudyColumnDtlDO对象", description = "专栏明细")
public class OnlineStudyColumnDtlEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "线上课程编号")
    @TableField(value = "online_study_code")
    private String onlineStudyCode;

    @Schema(description = "专栏编号")
    @TableField(value = "parent_study_code")
    private String parentStudyCode;

    @Schema(description = "排序号")
    @TableField(value = "sort_no")
    private Integer sortNo;


}
