package com.yoao.plugin.hl.dto.payment;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 新增订单支付明细并且支付-C端
 *
 * @author xl
 * @date 2020/12/15 10:02
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Tag(name = "新增订单支付明细并且支付-C端")
public class AddOrderTradeDtlAndPayReq extends BaseRequest {

    private static final long serialVersionUID = -6166511984085167671L;


    @Schema(description = "订单交易编号", required = true)
    private String orderTradeCode;

    @Schema(description = "客户编号", hidden = true)
    private String customerCode;

    @Schema(description = "交易名称")
    private String tradeName;

    @Schema(description = "支付总金额(单位为分)", required = true)
    private Integer paidTotalAmount;

    //---------------------支付中心相关参数----------------------------//

    @Schema(description = "支付类型，基于产品参数返回", required = true)
    public String payType;

    @Schema(description = "支付账号code", required = true)
    public String payConfigCode;

    @Schema(description = "备注信息(可选)")
    public String remarks;

    @Schema(description = "微信或支付宝OpenId(可选)")
    public String openId;

    @Schema(description = "附加数据(可选)")
    private String attach;

    @Schema(description = "付款账号名")
    private String payerAccountName;

    @Schema(description = "微信小程序登录code(wx.login获取),虚拟支付时必传,用于换取session_key计算用户态签名", required = false)
    private String wxCode;

    @Schema(hidden = true, description = "请求ip")
    public String clientIp;

    @Schema(description = "用户code", example = "11", hidden = true)
    private String userCode;

}
