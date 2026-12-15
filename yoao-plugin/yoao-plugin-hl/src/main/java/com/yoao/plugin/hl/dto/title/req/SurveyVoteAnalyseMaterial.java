package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/6/17 8:36
 */
@Data
@Schema(description = "调研问卷分析素材")
public class SurveyVoteAnalyseMaterial {
    @Schema(description = "附件链接")
    private String fileUrl;
    @Schema(description = "附件名称")
    private String fileName;
}
