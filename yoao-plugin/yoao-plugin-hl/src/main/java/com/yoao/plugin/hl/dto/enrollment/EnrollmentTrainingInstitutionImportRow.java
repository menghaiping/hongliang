package com.yoao.plugin.hl.dto.enrollment;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 培训机构导入模板行
 * </p>
 * 刻意不放「备注」列：库里的 remark 同时存着 logo 键，整列导入会把后台配好的 logo 洗掉，
 * 所以导入只覆盖机构自身的描述性字段，备注留给后台编辑。
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@Schema(description = "培训机构导入模板行")
public class EnrollmentTrainingInstitutionImportRow {

    @ExcelProperty("机构名称")
    @Schema(description = "机构名称，业务唯一键")
    private String institutionName;

    @ExcelProperty("联系电话")
    @Schema(description = "联系电话")
    private String contactPhone;

    @ExcelProperty("开课地区")
    @Schema(description = "开课地区")
    private String openingRegion;

    @ExcelProperty("开设课程")
    @Schema(description = "开设课程，多个用顿号或逗号分隔")
    private String offeredCourses;

    @ExcelProperty("详细地址")
    @Schema(description = "详细地址")
    private String detailedAddress;

    @ExcelProperty("机构简介")
    @Schema(description = "机构简介")
    private String institutionIntro;

    @ExcelProperty("官方网站")
    @Schema(description = "官方网站")
    private String officialWebsite;
}
