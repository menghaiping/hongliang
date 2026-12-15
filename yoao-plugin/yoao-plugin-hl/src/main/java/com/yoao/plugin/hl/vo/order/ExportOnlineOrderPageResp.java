package com.yoao.plugin.hl.vo.order;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/3/17 16:36
 */

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-03-17 16:36
 **/
@Tag(name = "导出音视频订单")
@Data
public class ExportOnlineOrderPageResp implements Serializable {
    private static final long serialVersionUID = 1884117189763915584L;

    @Schema(description = "订单code")
    @ExcelProperty("订单号")
    private String orderCode;

    @Schema(description = "订单日期")
    @ExcelProperty("下单时间")
    private String tradeDate;

    @Schema(description = "下单人code")
    @ExcelProperty("购买人id")
    private String customerUserId;

    @Schema(description = "下单人")
    @ExcelProperty("购买人名称")
    private String name;

    @Schema(description = "线上课程编码")
    @ExcelProperty("线上课程编码")
    private String onlineStudyCode;

    @Schema(description = "线上课程名称")
    @ExcelProperty("线上课程名称")
    private String title;

    @Schema(description = "售卖价格")
    @ExcelProperty("售卖价格")
    private String buyPrice;

    @Schema(description = "购买数量")
    @ExcelProperty("购买数量")
    private Integer buyNum;

    @Schema(description = "实收总金额")
    @ExcelProperty("实付金额")
    private Double realTotalAmount;

    @Schema(description = "订单状态、父：116062919671198888639960")
    @ExcelProperty("订单状态")
    private String orderStatus;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remarks;

    @Schema(description = "取消/关闭备注")
    @ExcelProperty("关闭备注")
    private String cancelRemarks;

}
