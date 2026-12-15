package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 院校专业查询结果
 */
@Data
@Schema(description = "院校专业查询结果")
public class SchoolMajorQueryResp {

    @Schema(description = "院校名称")
    private String schoolName;

    @Schema(description = "院校类别：公办/民办")
    private String schoolType;

    @Schema(description = "学制")
    private String durationYears;

    @Schema(description = "就读地")
    private String location;

    @Schema(description = "附注")
    private String remark;
}
