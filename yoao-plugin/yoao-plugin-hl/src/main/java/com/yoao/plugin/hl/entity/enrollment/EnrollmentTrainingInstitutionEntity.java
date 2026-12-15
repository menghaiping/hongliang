package com.yoao.plugin.hl.entity.enrollment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 培训机构信息表
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("enrollment_training_institution")
@Schema(description = "培训机构信息表")
public class EnrollmentTrainingInstitutionEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "机构名称")
    @TableField(value = "institution_name")
    private String institutionName;

    @Schema(description = "联系电话")
    @TableField(value = "contact_phone")
    private String contactPhone;

    @Schema(description = "开课地区")
    @TableField(value = "opening_region")
    private String openingRegion;

    @Schema(description = "开设课程")
    @TableField(value = "offered_courses")
    private String offeredCourses;

    @Schema(description = "详细地址")
    @TableField(value = "detailed_address")
    private String detailedAddress;

    @Schema(description = "机构简介")
    @TableField(value = "institution_intro")
    private String institutionIntro;

    @Schema(description = "官方网站")
    @TableField(value = "official_website")
    private String officialWebsite;

    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 品牌 logo 图片地址。库里没有独立列，存在 remark 的「logo=」键里，
     * 查询时由 SQL 用正则抽出来，新增 / 修改时由 Service 合并回 remark
     */
    @Schema(description = "品牌 logo 图片地址（存在 remark 里，非表字段）")
    @TableField(exist = false)
    private String logoUrl;
}
