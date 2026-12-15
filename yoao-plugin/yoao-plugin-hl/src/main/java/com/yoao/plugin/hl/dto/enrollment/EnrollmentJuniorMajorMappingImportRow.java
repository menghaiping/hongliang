package com.yoao.plugin.hl.dto.enrollment;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 专业对照导入模板行
 * </p>
 * 字段顺序即模板列顺序。分组序号（group_seq）是内部排序用，不放进模板，避免用户串列。
 * 年度由页面上选择后注入，模板里不出现这一列。
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@Schema(description = "专业对照导入模板行")
public class EnrollmentJuniorMajorMappingImportRow {

    @ExcelProperty("专科专业代码")
    @Schema(description = "专科专业代码，与年度、本科专业代码一起构成业务唯一键")
    private String juniorCode;

    @ExcelProperty("专科专业名称")
    @Schema(description = "专科专业名称")
    private String juniorName;

    @ExcelProperty("本科专业代码")
    @Schema(description = "本科专业代码（教育部国标码，如 100501K）")
    private String majorCode;

    @ExcelProperty("本科专业名称")
    @Schema(description = "本科专业名称")
    private String majorName;

    @ExcelProperty("招考专业代号")
    @Schema(description = "专升本招考专业代号（如 D3），省控线与招生计划用的是这套码")
    private String enrollMajorCode;

    @ExcelProperty("专业基础课代码")
    @Schema(description = "专业基础考试课程代码（01~13）")
    private String examSubjectCode;

    @ExcelProperty("考试科目")
    @Schema(description = "考试科目名称")
    private String examSubject;

    /**
     * 导入目标年度，页面上选，不从 Excel 读
     */
    @ExcelIgnore
    @Schema(description = "年度（页面选择注入）")
    private Integer year;
}
