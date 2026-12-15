package com.yoao.plugin.hl.dto.title.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 移动端-学科测评统计
 */
@Schema(description = "移动端-学科测评统计")
@Data
public class UaSubjectStatisticsDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "学科总答题人次（已提交）")
    private Integer answerCount;

    @Schema(description = "学科平均分")
    private BigDecimal avgScore;
}
