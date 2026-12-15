package com.yoao.plugin.hl.dto.enrollment;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.yoao.boot.excel.annotation.ExcelSelected;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 退役士兵考查导入模板行
 * </p>
 * 一行 = 某年度某院校某专业的某个考查类别，业务唯一键是
 * 「年度 + 院校代码 + 专业名称 + 考查类别代码」。
 * 字段顺序即模板列顺序；年度由页面上选择后注入，模板里不出现这一列。
 * <p>
 * 院校代码与考查类别代码在库里是允许为 NULL 的，但它们都是唯一索引的成分：
 * NULL 在 PG 的唯一索引里互不相等，留着会让同一行每导一次就多一条，
 * 所以这两列在导入时按必填处理。
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@Schema(description = "退役士兵考查导入模板行")
public class EnrollmentVeteranExaminationImportRow {

    @ExcelProperty("院校代码")
    @Schema(description = "院校代码，业务唯一键的一部分，必填")
    private String schoolCode;

    @ExcelProperty("院校名称")
    @Schema(description = "院校名称")
    private String schoolName;

    @ExcelProperty("院校类别")
    @ExcelSelected(source = {"公办", "民办"})
    @Schema(description = "院校类别：公办/民办")
    private String schoolType;

    @ExcelProperty("专业代码")
    @Schema(description = "专业代码")
    private String majorCode;

    @ExcelProperty("专业名称")
    @Schema(description = "专业名称，业务唯一键的一部分，必填")
    private String majorName;

    @ExcelProperty("考查类别")
    @Schema(description = "考查类别名称")
    private String examinationCategory;

    @ExcelProperty("考查类别代码")
    @Schema(description = "考查类别代码，业务唯一键的一部分，必填")
    private String examinationCategoryCode;

    @ExcelProperty("招生计划人数")
    @Schema(description = "招生计划人数")
    private Integer planCount;

    @ExcelProperty("学制")
    @Schema(description = "学制")
    private String durationYears;

    @ExcelProperty("学费（元/年）")
    @Schema(description = "学费，保留原文")
    private String tuitionFee;

    @ExcelProperty("备注")
    @Schema(description = "备注")
    private String remark;

    /**
     * 导入目标年度，页面上选，不从 Excel 读
     */
    @ExcelIgnore
    @Schema(description = "年度（页面选择注入）")
    private Integer year;
}
