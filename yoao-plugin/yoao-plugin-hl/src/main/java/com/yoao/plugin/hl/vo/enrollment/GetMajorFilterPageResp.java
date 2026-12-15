package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 报考专业筛选查询响应
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@Schema(description = "报考专业筛选查询响应")
public class GetMajorFilterPageResp {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "专科专业代码")
    private String juniorCode;

    @Schema(description = "专科专业名称")
    private String juniorName;

    @Schema(description = "本科专业代码")
    private String majorCode;

    @Schema(description = "本科专业名称")
    private String majorName;

    @Schema(description = "考试科目")
    private String examSubject;

    @Schema(description = "院校名称")
    private String schoolName;

    @Schema(description = "院校类别（公办/民办）")
    private String schoolType;

    @Schema(description = "就读城市")
    private String studyCity;

    @Schema(description = "学制")
    private String durationYears;

    @Schema(description = "年份")
    private Integer year;
}
