package com.yoao.plugin.hl.dto.enrollment;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 退役士兵考查查询请求
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "退役士兵考查查询请求")
public class GetVeteranExaminationPageReq extends PageRequest {

    @Schema(description = "年份（如：2026）")
    private Integer year;

    @Schema(description = "院校名称（模糊查询）")
    private String schoolName;

    @Schema(description = "专业名称（模糊查询）")
    private String majorName;

    @Schema(description = "考查类别（模糊查询）")
    private String examinationCategory;

    @Schema(description = "院校类别（公办/民办）")
    private String schoolType;
}
