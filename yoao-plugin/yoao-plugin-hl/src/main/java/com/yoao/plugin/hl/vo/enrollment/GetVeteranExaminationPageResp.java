package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 退役士兵考查查询响应
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@Schema(description = "退役士兵考查查询响应")
public class GetVeteranExaminationPageResp {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "院校代码")
    private String schoolCode;

    @Schema(description = "院校名称")
    private String schoolName;

    @Schema(description = "院校类别（公办/民办）")
    private String schoolType;

    @Schema(description = "专业代码")
    private String majorCode;

    @Schema(description = "专业名称")
    private String majorName;

    @Schema(description = "考查类别")
    private String examinationCategory;

    @Schema(description = "考查类别代码")
    private String examinationCategoryCode;

    @Schema(description = "招生计划人数")
    private Integer planCount;

    @Schema(description = "学制")
    private String durationYears;

    @Schema(description = "学费（元/年）")
    private String tuitionFee;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "年份")
    private Integer year;
}
