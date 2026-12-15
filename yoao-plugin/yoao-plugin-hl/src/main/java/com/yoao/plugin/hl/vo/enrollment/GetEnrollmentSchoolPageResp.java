package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 招生院校查询响应
 * </p>
 *
 * @author system
 * @since 2026-11-01
 */
@Data
@Schema(description = "招生院校查询响应")
public class GetEnrollmentSchoolPageResp {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "院校代码")
    private String schoolCode;

    @Schema(description = "院校名称")
    private String schoolName;

    @Schema(description = "院校类别：公办/民办")
    private String schoolType;

    @Schema(description = "就读地/所在地")
    private String location;

    @Schema(description = "招生网站")
    private String website;

    @Schema(description = "年度")
    private Integer year;
}
