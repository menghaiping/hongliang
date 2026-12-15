
package com.yoao.boot.pay.request;


import com.yoao.boot.pay.constanst.PaymentConstant;
import com.yoao.boot.pay.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 回调返回对象
 *
 * @author: oy
 * @since 2021年1月12日
 */
@Data
public class PayNotifyEntity {

    @Schema(description = "系统交易单明细编号", example = "SO010001")
    private String tradeNo;

    @Schema(description = "支付时间", example = "")
    private Date payTime;

    @Schema(description = "支付通道流水号，第三方返回的支付成功流水号", example = "1217752501201407033233368018")
    private String payNo;

    @Schema(description = "外部的商户单号，比如工银支付生成的外部商户单号", example = "1217752501201407033233368018")
    private String outMchOrderNo;

    //新增appId和openId
    //如果是小程序，需要获取union_id
    @Schema(description = "小程序ID", example = "111111")
    private String appId;

    @Schema(description = "用户标识", example = "")
    private String openId;

    @Schema(description = "支付客户端", example = "1、支付宝2、微信3、苹果")
    private String payClient;

    @Schema(description = "回调返回结果,第三方支付回写的字符值", example = "SUCCESS")
    private String notifyResult = PaymentConstant.STATUS_PAY_FAIL;

    @Schema(description = "日志id", hidden = true)
    private Long logId;

    @Schema(description = "日志状态", hidden = true)
    private String logStatus;

    @Schema(description = "mq状态", hidden = true)
    private String mqStatus;

    @Schema(description = "订单校验返回参数", hidden = true)
    private String verifiedResponseParams;

    private Response response = new Response();

    @Schema(description = "支付方式", hidden = true)
    private String payType;


}
