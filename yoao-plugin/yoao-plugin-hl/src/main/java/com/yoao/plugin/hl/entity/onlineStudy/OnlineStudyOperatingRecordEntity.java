package com.yoao.plugin.hl.entity.onlineStudy;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 线上课程操作记录（兼容 zhenghe-bmp 的 t_operating_record_log）
 * </p>
 *
 * @author tdd
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_online_study_operating_record")
@Tag(name = "OnlineStudyOperatingRecordEntity对象", description = "线上课程操作记录")
public class OnlineStudyOperatingRecordEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "线上课程编码")
    @TableField(value = "online_study_code")
    private String onlineStudyCode;

    @Schema(description = "操作内容，如 新建/编辑/上架/下架")
    @TableField(value = "operating_content")
    private String operatingContent;

    @Schema(description = "操作人编码（员工编码/客户编码）")
    @TableField(value = "operator")
    private Long operator;

    @Schema(description = "操作前状态字典值")
    @TableField(value = "operating_front_status")
    private String operatingFrontStatus;

    @Schema(description = "操作后状态字典值")
    @TableField(value = "operating_later_status")
    private String operatingLaterStatus;
}
