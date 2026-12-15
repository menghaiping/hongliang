package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 本科反向查询响应
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@Schema(description = "本科反向查询响应")
public class GetUndergraduateReverseQueryResp {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "本科专业代码")
    private String majorCode;

    @Schema(description = "本科专业名称")
    private String majorName;

    @Schema(description = "专科专业代码")
    private String juniorCode;

    @Schema(description = "专科专业名称")
    private String juniorName;

    @Schema(description = "考试科目")
    private String examSubject;

    @Schema(description = "年份")
    private Integer year;

    @Schema(description = "可报考该本科专业的专科专业列表")
    private List<JuniorMajorInfo> juniorMajorList;

    @Data
    @Schema(description = "专科专业信息")
    public static class JuniorMajorInfo {

        @Schema(description = "专科专业代码")
        private String juniorCode;

        @Schema(description = "专科专业名称")
        private String juniorName;

        @Schema(description = "考试科目")
        private String examSubject;
    }
}
