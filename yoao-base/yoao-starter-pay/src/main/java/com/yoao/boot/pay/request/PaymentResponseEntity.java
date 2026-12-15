package com.yoao.boot.pay.request;

import com.alibaba.fastjson.JSONObject;
import com.yoao.boot.pay.constanst.PaymentConstant;
import lombok.Data;

@Data
public class PaymentResponseEntity {
	
	private String  returnParams;
	private String requestParams;
	private JSONObject responseParams;
	
	private String resultCode = PaymentConstant.STATUS_PAY_FAIL;
	
	private String returnMsg;
	/**
	 * 币种
	 */
	private String ccy;

	 
}
