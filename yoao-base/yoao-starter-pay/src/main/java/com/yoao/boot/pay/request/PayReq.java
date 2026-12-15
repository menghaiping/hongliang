package com.yoao.boot.pay.request;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class PayReq extends BaseRequest {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

 	@Schema(description="支付类型,可选默认wxpay,alipay(支付宝) wxpay(微信支付),applepay(苹果支付),alipay-app-merchants(分账支付-支付宝)," +
			"wxpay-app-merchants(分账支付-微信app),wxpay-jsapi-merchants(分账支付-微信公众号),wxpay-mini-merchants(分账支付-小程序),douyinpay(抖音支付),paypalpay(Paypal支付)",required = true)
    public String payType;
 	
 	@Schema(description="订单交易明细编码,必选",required = true)
	@NotNull
    public String orderNo;

 	@Schema(description="订单名称",required = true)
    public String orderName;
 	
 	@Schema(description="支付金额",required = true)
 	private Integer orderAmount;
    
 	@Schema(description="备注信息(可选)")
    public String remarks;
 	 
 	@Schema(description="微信或支付宝OpenId(可选)")
    public String openId;
 	
 	@Schema(description="附加数据(可选)")
    private String attach;
 	
 	@Schema(description="微信appId",required = false)
    public String appId;

	@Schema(description="支付账号code",required = false)
	public String payConfigCode;

	@Schema(description="付款截止时间",required = false)
	private LocalDateTime payEndTime;

	@Schema(description = "订单抬头code")
	private String orderTradeCode;

	@Schema(description = "订单code")
	private String orderCode;

	@Schema(description = "微信小程序登录code(wx.login获取),虚拟支付时必传,用于换取session_key计算用户态签名",required = false)
	private String wxCode;

	@Schema(description = "虚拟支付道具ID(小程序后台-虚拟支付-道具配置),道具直购模式必传",required = false)
	private String productId;

	@Schema(hidden = true, description = "请求ip")
	public String clientIp;

}
