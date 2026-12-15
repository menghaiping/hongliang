package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

/**
 * @Author: yqp
 * @Date: 2021/1/4 10:42
 */
@Data
@Tag(name = "查询线上课程订单列表-入参")
public class GetOnlineOrderPageReq extends PageRequest {
	private static final long serialVersionUID = 6060412135673408130L;

	@Schema(description = "订单号")
	private String orderCode;

	@Schema(description = "订单状态")
	private String orderStatus;

	@Schema(description = "订单开始日期")
	private Long tradeDateStart;

	@Schema(description = "订单结束日期")
	private Long tradeDateEnd;

	@Schema(description = "支付流水号")
	private String orderTradeCode;

	@Schema(description = "支付流水明细号")
	private String tradeDtlCode;

	@Schema(description = "客户名称")
	private  String customerName;

	@Schema(description = "客户手机号")
	private  String customerMobile;

	@Schema(description = "客户code")
	private String customerCode;

	@Schema(description = "产品名称")
	private String productName;

	@Schema(description = "下单人手机号")
	private String buyerMobile;

	@Schema(description = "下单人名称")
	private String buyerName;

}
