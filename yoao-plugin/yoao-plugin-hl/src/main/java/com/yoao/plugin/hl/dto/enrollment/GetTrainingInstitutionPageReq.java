package com.yoao.plugin.hl.dto.enrollment;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 培训机构查询请求
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "培训机构查询请求")
public class GetTrainingInstitutionPageReq extends PageRequest {

    @Schema(description = "机构名称（模糊查询）")
    private String institutionName;

    @Schema(description = "开课地区（模糊查询）")
    private String openingRegion;

    @Schema(description = "开设课程（模糊查询）")
    private String offeredCourses;

    @Schema(description = "联系电话（模糊查询）")
    private String contactPhone;
}
