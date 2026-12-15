package com.yoao.plugin.hl.dto.enrollment;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 本科反向查询请求
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "本科反向查询请求")
public class GetUndergraduateReverseQueryReq extends PageRequest {

    @Schema(description = "年份（如：2026）")
    private Integer year;

    @Schema(description = "本科专业名称（模糊查询）")
    private String majorName;

    @Schema(description = "本科专业代码（精确查询）")
    private String majorCode;

    @Schema(description = "专科专业名称（模糊查询）")
    private String juniorName;

    @Schema(description = "考试科目（模糊查询）")
    private String examSubject;
}
