package com.yoao.plugin.hl.vo.payment;

import lombok.Data;

/**
 * <p>
 * 微信虚拟支付(米大师xpay)订单发货状态查询结果
 * </p>
 * <p>
 * 通过pay_v2.queryOrder查单后返回,核心字段:order.status<br>
 * 2-已支付待发货,3-发货中,4-已发货,5-已退款,6-已关闭
 * </p>
 *
 * @author oy
 * @since 2026/9/8
 */
@Data
public class VirtualOrderDeliveryResult {

	/** 是否查询成功 */
	private Boolean success;
	/** 失败时的原因 */
	private String errorMsg;

	/** 业务订单号 */
	private String orderNo;
	/** 用户openid */
	private String openId;

	/** 微信订单状态(order.status) */
	private Integer orderStatus;
	/** 是否已发货(status=4) */
	private Boolean delivered;

	/** 微信内部单号 */
	private String wxOrderId;
	/** 微信支付交易单号 */
	private String transactionId;
	/** 发货时间(unix秒级时间戳) */
	private Long provideTime;

	public static VirtualOrderDeliveryResult fail(String errorMsg) {
		VirtualOrderDeliveryResult result = new VirtualOrderDeliveryResult();
		result.setSuccess(Boolean.FALSE);
		result.setErrorMsg(errorMsg);
		return result;
	}
}
