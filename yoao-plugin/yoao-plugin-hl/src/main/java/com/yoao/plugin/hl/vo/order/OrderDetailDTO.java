package com.yoao.plugin.hl.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 功能描述
 *
 * @author xl
 * @date 2021/1/27 14:35
 */
@Data
@Tag(name = "下单返回订单DTO")
public class OrderDetailDTO implements Serializable {

    private static final long serialVersionUID = 8442150058110504812L;

    @Schema(description = "订单编号")
    private String orderCode;

    @Schema(description = "字典订单业务类型code;父code:116062913032128888508595;线下课程购买、线下课程升级、降级、线下课期、卡分销、购卡、大脑币充值、课程钱包充值、线上课程订单")
    private String tradeType;

    @Schema(description = "订单日期")
    private LocalDateTime tradeDate;

    @Schema(description = "订单明细编号codes")
    private List<OrderDtlDetailResp> orderDtlCodes;

}
