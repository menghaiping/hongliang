package com.yoao.plugin.hl.dto.enrollment;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.yoao.boot.excel.annotation.ExcelSelected;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 院校录取分数导入模板行
 * </p>
 * 字段顺序即模板列顺序；年度由页面上选择后注入，模板里不出现这一列。
 * <p>
 * 库里的唯一索引是「COALESCE(school_code, school_name) + major_name + year」，
 * 也就是说院校代码可以空着（早年数据只有校名），所以模板里院校代码不是必填项，
 * 但两者至少要有一个，否则这一行没有可对照的身份。
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@Schema(description = "院校录取分数导入模板行")
public class EnrollmentSchoolAdmissionScoreImportRow {

    @ExcelProperty("院校代码")
    @Schema(description = "院校代码，可空；与院校名称至少填一个")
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
    @Schema(description = "专业名称，与院校、年度一起构成业务唯一键")
    private String majorName;

    @ExcelProperty("录取最低分")
    @Schema(description = "录取最低分（总分）")
    private Integer minScore;

    @ExcelProperty("录取最高分")
    @Schema(description = "录取最高分（总分）")
    private Integer maxScore;

    @ExcelProperty("录取平均分")
    @Schema(description = "录取平均分（总分）")
    private Integer avgScore;

    @ExcelProperty("招生计划人数")
    @Schema(description = "招生计划人数")
    private Integer planCount;

    @ExcelProperty("实际录取人数")
    @Schema(description = "实际录取人数")
    private Integer admissionCount;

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
