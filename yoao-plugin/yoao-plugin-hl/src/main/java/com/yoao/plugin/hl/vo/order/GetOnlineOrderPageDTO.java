package com.yoao.plugin.hl.vo.order;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author: yqp
 * @Date: 2021/1/4 10:42
 */
@Data
@Tag(name = "查询线上课程订单")
public class GetOnlineOrderPageDTO extends PageRequest {
    private static final long serialVersionUID = 4307724539486261696L;

    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "订单code")
    private String orderCode;

    @Schema(description = "交易流水号")
    private String orderTradeCode;

    @Schema(description = "下单人id")
    private String customerUserId;

    @Schema(description = "下单人code")
    private String customerCode;

    @Schema(description = "下单人")
    private String name;

    @Schema(description = "电话")
    private String mobile;

    @Schema(description = "订单日期")
    private LocalDateTime tradeDate;

    @Schema(description = "是否转增、字典父code:1596682955895228010358")
    private String isGiftShare;

    @Schema(description = "实收总金额")
    private Integer realTotalAmount;

    @Schema(description = "订单状态、父：116062919671198888639960")
    private String orderStatus;

    @Schema(description = "成交人编号")
    private String clinchEmployeeCode;

    @Schema(description = "成交人姓名")
    private String clinchEmployeeName;

    @Schema(description = "平台商户code")
    private String merchantCode;

    @Schema(description = "平台商户")
    private String merchantName;

    @Schema(description = "支付状态、父：1202012151425148888310175")
    private String payStatus;

    @Schema(description = "支付方式、父：1202012311531038888936808")
    private String paymentModeType;

    @Schema(description = "客户头像")
    private String headImg;

    @Schema(description = "推荐人code")
    private String shareCustomerCode;

    @Schema(description = "推荐人名称")
    private String shareCustomerName;

    @Schema(description = "订单来源")
    private String tradeSourceType;

    @Schema(description = "订单类型")
    private String tradeType;
    
    @Schema(description = "订单明细")
    private List<OnlineOrderDTO> onlineOrderDto;

    @Schema(description = "取消/关闭备注")
    private String cancelRemarks;

    @Schema(description = "操作人")
    private Long updateBy;

    @Schema(description = "操作时间")
    private LocalDateTime gmtModified;

}
