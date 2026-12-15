package com.yoao.plugin.hl.dto.enrollment;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 院校招生计划查询请求
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "院校招生计划查询请求")
public class GetEnrollmentSchoolMajorPageReq extends PageRequest {

    @Schema(description = "年份（如：2026）")
    private Integer year;

    @Schema(description = "本科专业名称（模糊查询）")
    private String majorName;

    @Schema(description = "院校名称（模糊查询）")
    private String schoolName;

    @Schema(description = "院校类别（公办/民办）")
    private String schoolType;

    @Schema(description = "是否包含普通计划（0-否，1-是）")
    private Integer includeNormal;

    @Schema(description = "是否包含退役士兵计划（0-否，1-是）")
    private Integer includeVeteran;

    @Schema(description = "是否包含建档立卡计划（0-否，1-是）")
    private Integer includePoverty;
}
