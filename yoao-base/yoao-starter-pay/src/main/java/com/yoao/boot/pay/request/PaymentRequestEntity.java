package com.yoao.boot.pay.request;


import com.yoao.boot.pay.entity.PaymentConfigEntity;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PaymentRequestEntity {
	
	private String  userCode;

	private String deviceId;

	private String clientIp;

	private long applicationId;

	private PaymentConfigEntity paymentConfigEntity;

	private PayReq payReq;
	  
 	private int totalFee;
	//付款截止时间
	private LocalDateTime payEndTime;
    
}
