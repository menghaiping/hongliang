package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 朗读明细分页请求
 *
 * @author cys
 * @date 2026-10-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "朗读明细分页请求")
public class ReadingDetailPageRequest extends PageRequest {

    @Schema(description = "客户姓名")
    private String customerUserName;

    @Schema(description = "统计日期开始-时间戳")
    private Long startTimeLong;

    @Schema(description = "统计日期结束-时间戳")
    private Long endTimeLong;

    @Schema(description = "统计日期开始", hidden = true)
    private LocalDate startDate;

    @Schema(description = "统计日期结束", hidden = true)
    private LocalDate endDate;
}
