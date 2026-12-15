package com.yoao.plugin.hl.dto.enrollment;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 省控分数线导入模板行
 * </p>
 * 分数线按文本读入：Excel 里「168」「168.0」「1 68」都可能出现，
 * 直接映射成 Integer 会在格式不对时整行读崩，交给业务侧统一解析并给出行号提示。
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@Schema(description = "省控分数线导入模板行")
public class EnrollmentScoreLineImportRow {

    @ExcelProperty("本科专业代码")
    @Schema(description = "本科专业代码，与年度一起构成业务唯一键")
    private String majorCode;

    @ExcelProperty("本科专业名称")
    @Schema(description = "本科专业名称")
    private String majorName;

    @ExcelProperty("省控分数线")
    @Schema(description = "省控分数线（文本读入，落库前转数字）")
    private String scoreLine;

    /**
     * 导入目标年度，页面上选，不从 Excel 读
     */
    @ExcelIgnore
    @Schema(description = "年度（页面选择注入）")
    private Integer year;
}
