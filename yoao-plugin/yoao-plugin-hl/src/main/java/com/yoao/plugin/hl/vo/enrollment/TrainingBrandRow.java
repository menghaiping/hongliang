package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 培训机构品牌页的中间行：机构表里 remark 是「键：值 | 键：值」的自由文本，
 * 由 SQL 用正则把「工商主体 / 站内排序 / 入驻 / logo」抽成独立字段
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
@Schema(description = "培训机构品牌页中间行")
public class TrainingBrandRow {

    @Schema(description = "机构ID")
    private Long id;

    @Schema(description = "机构/品牌名称")
    private String institutionName;

    @Schema(description = "工商主体（页面「机构名称」一行展示的主体）")
    private String businessEntity;

    @Schema(description = "品牌 logo 图片地址")
    private String logoUrl;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "开课地区原始串，顿号分隔")
    private String openingRegion;

    @Schema(description = "开设科目原始串，顿号分隔（复合科目名内部也带顿号）")
    private String offeredCourses;

    @Schema(description = "校区原始串，格式「城市·校区名：地址」，分号分隔")
    private String detailedAddress;

    @Schema(description = "机构简介")
    private String institutionIntro;

    @Schema(description = "官方网站")
    private String officialWebsite;

    @Schema(description = "站内排序权重，小的靠前")
    private Integer stationOrder;

    @Schema(description = "已收录年数")
    private Integer yearsOnboard;
}
