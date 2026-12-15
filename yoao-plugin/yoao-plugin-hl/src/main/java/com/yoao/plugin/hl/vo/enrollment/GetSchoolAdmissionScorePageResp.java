package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 院校录取分数查询响应
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@Schema(description = "院校录取分数查询响应")
public class GetSchoolAdmissionScorePageResp {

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

    @Schema(description = "年份")
    private Integer year;

    @Schema(description = "录取最低分（总分）")
    private Integer minScore;

    @Schema(description = "录取最高分（总分）")
    private Integer maxScore;

    @Schema(description = "录取平均分（总分）")
    private Integer avgScore;

    @Schema(description = "招生计划人数")
    private Integer planCount;

    @Schema(description = "实际录取人数")
    private Integer admissionCount;

    @Schema(description = "备注")
    private String remark;
}
