package com.yoao.plugin.hl.vo.payment;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

/**
 * @Author: yqp
 * @Date: 2021/1/7 14:49
 */
@Data
@Tag(name = "查询终端支付方式")
public class GetPaymentModeListResp {

    private static final long serialVersionUID = -8235955935559794112L;

    @Schema(description = "字典支付方式,APP支付宝、微信公众号、微信小程序等、父：1202012311531038888936808")
    private String paymentModeType;

    @Schema(description = "支付账号配置信息")
    private String paymentConfigCode;

    @Schema(description = "支付显示名称")
    private String paymentName;

    @Schema(description = "支付显示LOGO")
    private String paymentLogo;

}
