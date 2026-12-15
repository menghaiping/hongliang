package com.yoao.plugin.hl.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 下单返回DTO
 *
 * @author xl
 * @date 2021/1/12 11:27
 */
@Data
@Tag(name = "下单返回DTO")
public class AddOrderReturnDTO implements Serializable {

    private static final long serialVersionUID = -7680294816400175682L;

    @Schema(description = "交易表编号")
    private String orderTradeCode;

    @Schema(description = "交易待支付金额")
    private Integer unpaidTotalAmount;

    @Schema(description = "订单详情")
    private List<OrderDetailDTO> orderDetail;

    //-------------------升级订单-----------------------//

    @Schema(description = " 课程code,课程订单拓展表code")
    Map<String, String> offlineCourseCodeMap;

    @Schema(description = "订单是否需要销售审核")
    private Boolean isMarketReview = Boolean.FALSE;

}
