package com.yoao.plugin.hl.dto.enrollment;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 专业竞争热度查询请求
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "专业竞争热度查询请求")
public class GetMajorCompetitionHeatPageReq extends PageRequest {

    @Schema(description = "年份（如：2026）")
    private Integer year;

    @Schema(description = "本科专业名称（模糊查询）")
    private String majorName;

    @Schema(description = "专科专业名称（模糊查询）")
    private String juniorName;

    @Schema(description = "竞争热度等级（1-低，2-中，3-高，4-极高）")
    private Integer heatLevel;

    @Schema(description = "排序方式（attentionCount-按关注度，admissionRatio-按报录比）")
    private String sortBy;
}
