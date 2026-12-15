package com.yoao.plugin.hl.vo.reading;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 朗读音频统计-响应参数
 */
@Data
@Schema(description = "朗读音频统计-响应参数")
public class ReadingStatisticsView implements Serializable {

    @Schema(description = "X轴显示名称（日期）")
    private String xAxisName;

    @Schema(description = "Y轴统计值(所有)")
    private Integer allCount;

    @Schema(description = "朗读时长（小时）")
    private BigDecimal durationHours;

}
