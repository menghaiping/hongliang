package com.yoao.boot.pay.request;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

/**
 * <p>
 * 微信小程序虚拟支付-发货通知数据
 * 事件:xpay_goods_deliver_notify(道具/现金单支付成功发货通知)
 * 微信通过消息推送POST到商户配置的回调URL,同一OutTradeNo可能重复推送
 * </p>
 *
 * @author oy
 * @since 2026/8/31
 */
@Data
public class PayVirtualNotifyData {

	@JSONField(name = "Event")
	private String event;

	@JSONField(name = "OpenId")
	private String openId;

	@JSONField(name = "OutTradeNo")
	private String outTradeNo;

	@JSONField(name = "Env")
	private Integer env;

	@JSONField(name = "RetryTimes")
	private Integer retryTimes;

	@JSONField(name = "WeChatPayInfo")
	private WeChatPayInfo weChatPayInfo;

	@JSONField(name = "GoodsInfo")
	private GoodsInfo goodsInfo;

	/**
	 * 微信支付信息
	 */
	@Data
	public static class WeChatPayInfo {

		@JSONField(name = "MchOrderNo")
		private String mchOrderNo;

		@JSONField(name = "TransactionId")
		private String transactionId;

		/** 支付时间,秒级时间戳 */
		@JSONField(name = "PaidTime")
		private Long paidTime;
	}

	/**
	 * 道具信息
	 */
	@Data
	public static class GoodsInfo {

		@JSONField(name = "ProductId")
		private String productId;

		@JSONField(name = "Quantity")
		private Integer quantity;

		/** 道具单价,单位:分 */
		@JSONField(name = "OrigPrice")
		private Integer origPrice;

		/** 实际支付金额,单位:分 */
		@JSONField(name = "ActualPrice")
		private Integer actualPrice;

		/** 商户透传数据,下单时attach原样返回 */
		@JSONField(name = "Attach")
		private String attach;
	}
}
