package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 培训机构查询响应
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@Schema(description = "培训机构查询响应")
public class GetTrainingInstitutionPageResp {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "机构名称")
    private String institutionName;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "开课地区")
    private String openingRegion;

    @Schema(description = "开设课程")
    private String offeredCourses;

    @Schema(description = "详细地址")
    private String detailedAddress;

    @Schema(description = "机构简介")
    private String institutionIntro;

    @Schema(description = "官方网站")
    private String officialWebsite;

    @Schema(description = "品牌 logo 图片地址（从 remark 的 logo= 键抽出）")
    private String logoUrl;

    @Schema(description = "备注")
    private String remark;
}
