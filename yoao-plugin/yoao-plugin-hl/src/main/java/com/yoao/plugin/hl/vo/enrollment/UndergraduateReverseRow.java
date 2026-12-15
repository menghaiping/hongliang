package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 本科反向查询页的对照表中间行（专科→本科，一行一个专科专业代码）
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
@Schema(description = "本科反向查询页中间行")
public class UndergraduateReverseRow {

    @Schema(description = "专科专业代码")
    private String juniorCode;

    @Schema(description = "专科专业名称")
    private String juniorName;

    @Schema(description = "本科专业代码（国标码）")
    private String majorCode;

    @Schema(description = "本科专业名称")
    private String majorName;

    @Schema(description = "专业代号（招考代号）")
    private String enrollMajorCode;

    @Schema(description = "考试科目代码")
    private String examSubjectCode;

    @Schema(description = "专业基础课名称")
    private String examSubject;

    @Schema(description = "年份")
    private Integer year;
}
