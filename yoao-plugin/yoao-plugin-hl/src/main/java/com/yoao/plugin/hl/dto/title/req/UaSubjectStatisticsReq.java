package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 移动端-学科测评统计请求参数
 */
@Schema(description = "移动端-学科测评统计请求参数")
@Data
public class UaSubjectStatisticsReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "归属分组（学科）", required = true)
    private String belongGroup;

    @Schema(description = "试卷名称")
    private String paperOrSurveyVoteName;
}
