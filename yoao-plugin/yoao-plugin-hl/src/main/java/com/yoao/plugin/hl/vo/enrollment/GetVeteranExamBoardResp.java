package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 退役士兵联合考查页响应（对标参考站「河南普通专升本退役大学生士兵免试联合考查高校及报考专业考查类别查询」页面）
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
@Schema(description = "退役士兵联合考查页响应")
public class GetVeteranExamBoardResp {

    @Schema(description = "归一后的专业基名（已去掉「(师范)」「（学制三年）」这类括号后缀）")
    private String majorName;

    @Schema(description = "命中的原始专业名集合（如「计算机科学与技术」「计算机科学与技术(师范)」），用于页面说明")
    private List<String> matchedMajorNames;

    @Schema(description = "考查类别，如「计算机基础」")
    private String examinationCategory;

    @Schema(description = "考查类别代码，如「51」")
    private String examinationCategoryCode;

    @Schema(description = "数据所属年度")
    private Integer year;

    @Schema(description = "可选年度（下拉框用），倒序")
    private List<Integer> years;

    @Schema(description = "牵头高校；备注里没写牵头高校时为 null")
    private LeadingSchool leadingSchool;

    @Schema(description = "牵头高校数量（0 或 1，备注缺失时为 0）")
    private Integer leadingSchoolCount;

    @Schema(description = "配合高校，已按院校名拼音序编号；不含牵头高校")
    private List<PartnerSchool> partnerSchools;

    @Schema(description = "配合高校数量")
    private Integer partnerSchoolCount;

    @Schema(description = "招生计划总人数（各配合高校 planCount 之和）")
    private Integer totalPlanCount;

    @Schema(description = "考查方案文档链接；该年度未入库时为 null，页面隐藏「考查方案」整行")
    private String examPlanUrl;

    @Schema(description = "是否查到数据")
    private Boolean hasData;

    @Data
    @Schema(description = "牵头高校")
    public static class LeadingSchool {

        @Schema(description = "院校代码（备注里只有院校名，代码与性质从院校字典补齐，查不到为 null）")
        private String schoolCode;

        @Schema(description = "院校名称")
        private String schoolName;

        @Schema(description = "院校类别（公办/民办）")
        private String schoolType;
    }

    @Data
    @Schema(description = "配合高校")
    public static class PartnerSchool {

        @Schema(description = "序号，从 1 开始")
        private Integer seq;

        @Schema(description = "院校代码")
        private String schoolCode;

        @Schema(description = "院校名称")
        private String schoolName;

        @Schema(description = "院校类别（公办/民办）")
        private String schoolType;
    }
}
