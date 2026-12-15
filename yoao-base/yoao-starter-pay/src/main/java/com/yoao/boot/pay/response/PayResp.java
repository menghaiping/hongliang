package com.yoao.boot.pay.response;


import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Tag(name="支付请求返回结构体")
public class PayResp implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 7039651156239733390L;

	
	@Schema(description="跳转URL")
    public String url;

	@Schema(description="提交内容,post body")
    public String pb;

	@Schema(description="交易单明细编号--交易流水号")
	public String orderTradeDtlCode;

	@Schema(description="二维码地址")
	public String codeUrl;

	@Schema(description="处理响应结果")
    public Response response = new Response();

	@Schema(description="交易截止支付时间")
	private LocalDateTime payEndTime;

}
