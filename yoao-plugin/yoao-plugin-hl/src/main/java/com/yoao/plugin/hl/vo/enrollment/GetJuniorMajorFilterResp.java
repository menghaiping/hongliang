package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 专科专业可报考本科专业筛选响应（对标参考站「XXXX年河南普通专升本报考专业筛选」页面）
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
@Schema(description = "专科专业可报考本科专业筛选响应")
public class GetJuniorMajorFilterResp {

    @Schema(description = "查询的专科专业名称")
    private String juniorName;

    @Schema(description = "专科专业代码；同名专业存在新旧两个国标码时取其一，完整码集合见 juniorCodes")
    private String juniorCode;

    @Schema(description = "命中的专科专业代码集合；同名跨版本换过国标码时会有多个（如 510201/610201），接口已按专业名合并结果，不会重复出行")
    private List<String> juniorCodes;

    @Schema(description = "实际使用的报考年度（专业对照表与招生院校所属年度）；传入年度无数据时会降级到该专科专业的最近年度")
    private Integer year;

    @Schema(description = "省控线年度（页面「⌞ 分数」列取这一年的省控线），默认 year-1")
    private Integer scoreLineYear;

    @Schema(description = "符合条件的本科专业总数")
    private Integer total;

    @Schema(description = "本科专业列表，按省控线降序、同分按国标码升序，无省控线的排最后")
    private List<MajorFilterItem> majors;

    @Data
    @Schema(description = "单个可报考本科专业")
    public static class MajorFilterItem {

        @Schema(description = "专升本招考专业代号（页面专业名前的 A8/T3/48），省控线与招生计划都用这套码")
        private String enrollMajorCode;

        @Schema(description = "本科专业国标码（如 080901），招生院校表按这个码关联")
        private String majorCode;

        @Schema(description = "本科专业名称")
        private String majorName;

        @Schema(description = "考试科目代码（01~13）")
        private String examSubjectCode;

        @Schema(description = "专业基础考试课程名称（如 高等数学）")
        private String examSubject;

        @Schema(description = "考试科目展示串（如 公共英语，高等数学）")
        private String examSubjectDisplay;

        @Schema(description = "省控最低录取分数线（scoreLineYear 年度），未招生时为 null")
        private Integer scoreLine;

        @Schema(description = "省控线状态：SCORE=有分数线，NOT_ENROLLED=该年度未招生（页面显示「-」）")
        private String scoreLineStatus;

        @Schema(description = "报考年度公办院校数")
        private Integer publicSchoolCount;

        @Schema(description = "报考年度民办院校数")
        private Integer privateSchoolCount;

        @Schema(description = "报考年度院校性质待定数（school_type 缺失且院校字典也查不到时的兜底计数）")
        private Integer unknownSchoolCount;

        @Schema(description = "报考年度招生院校总数")
        private Integer totalSchoolCount;

        @Schema(description = "上一年度公办院校数（用于同比文案）")
        private Integer prevPublicSchoolCount;

        @Schema(description = "上一年度民办院校数（用于同比文案）")
        private Integer prevPrivateSchoolCount;

        @Schema(description = "公办院校数较上一年度变化（正=增加，负=减少）")
        private Integer publicChange;

        @Schema(description = "民办院校数较上一年度变化（正=增加，负=减少）")
        private Integer privateChange;

        @Schema(description = "同比文案，如「与2026年相比，公办学校数量不变，民办学校增加3所。」")
        private String changeText;

        @Schema(description = "报考年度招生院校明细（页面展开后展示：院校名 + 性质 + 城市）")
        private List<SchoolItem> schools;
    }

    @Data
    @Schema(description = "招生院校明细")
    public static class SchoolItem {

        @Schema(description = "院校代码")
        private String schoolCode;

        @Schema(description = "院校名称")
        private String schoolName;

        @Schema(description = "院校性质：public=公办，private=民办，unknown=待定")
        private String schoolType;

        @Schema(description = "院校性质展示名：公办 / 民办 / 待定")
        private String schoolTypeName;

        @Schema(description = "院校所在地，如 郑州；数据缺失时为 null")
        private String city;

        @Schema(description = "较上一年度变化：NEW=新增招生院校，KEPT=延续招生")
        private String changeType;
    }
}
