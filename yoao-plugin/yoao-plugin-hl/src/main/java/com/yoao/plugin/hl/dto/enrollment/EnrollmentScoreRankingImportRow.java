package com.yoao.plugin.hl.dto.enrollment;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 一分一段排名导入模板行
 * </p>
 * 一行 = 某年度某本科专业某分数段的排名，业务唯一键是「专业代码 + 年度 + 分数」。
 * 字段顺序即模板列顺序；年度由页面上选择后注入，模板里不出现这一列。
 * <p>
 * 一分一段一年上万行（2026 年 1.3 万行），日常还是靠采集脚本入库，
 * 这份模板主要给「往年数据修正」和「官方补发完整表」用。
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@Schema(description = "一分一段排名导入模板行")
public class EnrollmentScoreRankingImportRow {

    @ExcelProperty("本科专业代码")
    @Schema(description = "本科专业代码，与年度、分数一起构成业务唯一键")
    private String majorCode;

    @ExcelProperty("本科专业名称")
    @Schema(description = "本科专业名称")
    private String majorName;

    @ExcelProperty("分数")
    @Schema(description = "分数（业务唯一键的一部分，不能为空）")
    private Integer score;

    @ExcelProperty("本分数段人数")
    @Schema(description = "该分数段人数")
    private Integer segmentCount;

    @ExcelProperty("累计人数")
    @Schema(description = "该分数及以上的累计人数")
    private Integer cumulativeCount;

    @ExcelProperty("全省排名")
    @Schema(description = "该分数的最低排名")
    private Integer provinceRank;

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
