package com.yoao.plugin.hl.vo.reading;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 朗读明细视图
 *
 * @author cys
 * @date 2026-10-26
 */
@Data
@Schema(description = "朗读明细")
public class ReadingDetailView {

    @Schema(description = "客户姓名")
    @ExcelProperty("客户姓名")
    private String customerUserName;

    @Schema(description = "客户手机号")
    @ExcelProperty("客户手机号")
    private String customerUserPhone;

    @Schema(description = "统计日期")
    @ExcelProperty("统计日期")
    private String statisticsDate;

    @Schema(description = "朗读次数")
    @ExcelProperty("朗读次数")
    private Integer readCount;

    @Schema(description = "朗读时长（分钟）")
    @ExcelProperty("朗读时长（分钟）")
    private BigDecimal durationMinutes;
}
