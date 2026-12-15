package com.yoao.plugin.hl.dto.enrollment;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.yoao.boot.excel.annotation.ExcelSelected;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 院校招生专业（招生计划）导入模板行
 * </p>
 * 一行 = 某年度某院校某国标专业。
 * 字段顺序即模板列顺序；年度由页面上选择后注入，模板里不出现这一列。
 * <p>
 * 模板里没有计划数四列：招生计划的权威表是 enrollment_major_plan
 * （年度×院校×考试类别×计划类型），本表的计划数只是 ETL 派生回填的只读副本，
 * 一旦允许导入就会和官方 PDF 两个口径打架。学制、师范/艺术标记、学费这些
 * 本表独有的属性仍然可导。
 * <p>
 * 「是否师范类／是否艺术类」库里是 smallint（0 否 1 是），模板里也就用 0/1，
 * 不用「是/否」：底稿是从库里导出的 0/1，用汉字当表头值会在「导出→改→导回」的
 * 往返里对不上，用户还得逐格翻译。
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@Schema(description = "院校招生专业导入模板行")
public class EnrollmentSchoolMajorImportRow {

    @ExcelProperty("院校代码")
    @Schema(description = "院校代码，与专业代码、年度一起构成业务唯一键")
    private String schoolCode;

    @ExcelProperty("院校名称")
    @Schema(description = "院校名称")
    private String schoolName;

    @ExcelProperty("院校类别")
    @ExcelSelected(source = {"公办", "民办"})
    @Schema(description = "院校类别：公办/民办")
    private String schoolType;

    @ExcelProperty("专业代码")
    @Schema(description = "专业代码（教育部国标码）")
    private String majorCode;

    @ExcelProperty("专业名称")
    @Schema(description = "专业名称")
    private String majorName;

    @ExcelProperty("学制")
    @Schema(description = "学制，如「2年制」")
    private String durationYears;

    @ExcelProperty("是否师范类（1是0否）")
    @Schema(description = "是否师范类：1=是，0=否，空=未填")
    private Integer isNormal;

    @ExcelProperty("是否艺术类（1是0否）")
    @Schema(description = "是否艺术类：1=是，0=否，空=未填")
    private Integer isArt;

    @ExcelProperty("学费（元/年）")
    @Schema(description = "学费，保留原文（可能是「5000」「待定」）")
    private String tuitionFee;

    @ExcelProperty("住宿费（元/年）")
    @Schema(description = "住宿费，保留原文")
    private String accommodationFee;

    @ExcelProperty("办学地点")
    @Schema(description = "办学地点")
    private String studyLocation;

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
