package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 本科反向查询页响应（对标参考站「河南普通专升本本科对照专科专业反向查询」页面）
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
@Schema(description = "本科反向查询页响应")
public class GetUndergraduateReverseBoardResp {

    @Schema(description = "归一的本科专业基名（已剥掉「（本科层次职业教育专业）」这类括号后缀）")
    private String majorName;

    @Schema(description = "同一招考代号下的其它本科专业名称，用于「本专业存在多个名称」提示")
    private List<String> matchedMajorNames;

    @Schema(description = "数据所属年度")
    private Integer year;

    @Schema(description = "可选年度（下拉框用），倒序")
    private List<Integer> years;

    @Schema(description = "专业代号（招考代号），如「51」")
    private String enrollMajorCode;

    @Schema(description = "考试科目代码，如「04」")
    private String examSubjectCode;

    @Schema(description = "专业基础课名称，如「高等数学」")
    private String examSubject;

    @Schema(description = "完整考试科目，已拼上公共英语，如「公共英语，高等数学」")
    private String examSubjectDisplay;

    @Schema(description = "可报考该本科专业的专科专业数量（按专业名去重）")
    private Integer juniorCount;

    @Schema(description = "可报考该本科专业的专科专业，已按专业名拼音序编号")
    private List<JuniorMajor> juniorMajors;

    @Schema(description = "专业热度（该专业累计被查询人次）；无记录时为 0")
    private Integer heat;

    @Schema(description = "历年省控分数线，按年份升序，供折线图从左到右绘制")
    private List<ScoreLineChartResp.ScoreLinePoint> scoreLines;

    @Schema(description = "省控线起始年份，无数据时为空")
    private Integer scoreLineStartYear;

    @Schema(description = "省控线截止年份，无数据时为空")
    private Integer scoreLineEndYear;

    @Schema(description = "是否查到对照数据")
    private Boolean hasData;

    @Data
    @Schema(description = "可报考的专科专业")
    public static class JuniorMajor {

        @Schema(description = "序号，从 1 开始")
        private Integer seq;

        @Schema(description = "专科专业名称")
        private String juniorName;

        @Schema(description = "专科专业代码集合；同名专业存在新旧两个国标码时为多条")
        private List<String> juniorCodes;

        @Schema(description = "考试科目，如「公共英语，高等数学」")
        private String examSubject;
    }
}
