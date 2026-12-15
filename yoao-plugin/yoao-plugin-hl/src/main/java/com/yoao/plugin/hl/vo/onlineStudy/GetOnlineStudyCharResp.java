package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 获取线上课程学习数据计数图表数据 - 返回参数
 */
@Data
public class GetOnlineStudyCharResp implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "年份-第几周,年份-第几月", hidden = true)
    private String date;

    @Schema(description = "计数")
    private Long value;

    @Schema(description = "年份", hidden = true)
    private String year;

    @Schema(description = "月数或周数", hidden = true)
    private String monthOrWeek;

    @Schema(description = "周开始时间", hidden = true)
    private String startTime;

    @Schema(description = "周结束时间", hidden = true)
    private String endTime;

    @Schema(description = "开始-结束时间")
    private String xaxisName;
}
