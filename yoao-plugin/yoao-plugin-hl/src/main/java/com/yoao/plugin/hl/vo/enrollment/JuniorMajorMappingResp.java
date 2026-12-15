package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 专业对照与科目查询响应
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@Schema(description = "专业对照与科目查询响应")
public class JuniorMajorMappingResp {

    @Schema(description = "专科专业代码")
    private String juniorCode;

    @Schema(description = "专科专业名称")
    private String juniorName;

    @Schema(description = "对照表累计查看人次（专业热度，对标参考站「该专业的对照表已经被 N 人次查询过」），无记录时为 0")
    private Integer attentionCount;

    @Schema(description = "可报考的本科专业列表")
    private List<MajorInfo> majorList;

    @Schema(description = "历年省控分数线（用于折线图）")
    private List<Map<String, Object>> scoreLineChart;

    @Data
    @Schema(description = "本科专业信息")
    public static class MajorInfo {

        @Schema(description = "本科专业代码（教育部国标码，如 100501K）")
        private String majorCode;

        @Schema(description = "专升本招考专业代号（如 D3），前台「专业代号」列应该绑这个字段")
        private String enrollMajorCode;

        @Schema(description = "本科专业名称")
        private String majorName;

        @Schema(description = "考试科目代码（01~13，如 10）")
        private String examSubjectCode;

        @Schema(description = "专业基础考试课程名称（如 中医基础）")
        private String examSubject;

        @Schema(description = "考试科目展示串（如 公共英语，中医基础）")
        private String examSubjectDisplay;
    }
}
