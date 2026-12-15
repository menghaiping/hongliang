package com.yoao.plugin.hl.dto.enrollment;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 招生院校查询请求
 * </p>
 *
 * @author system
 * @since 2026-11-01
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "招生院校查询请求")
public class GetEnrollmentSchoolPageReq extends PageRequest {

    @Schema(description = "院校名称（模糊查询）")
    private String schoolName;

    @Schema(description = "院校代码（模糊查询）")
    private String schoolCode;

    @Schema(description = "院校类别：公办/民办")
    private String schoolType;

    @Schema(description = "所在地（模糊查询）")
    private String location;

    @Schema(description = "年度")
    private Integer year;
}
