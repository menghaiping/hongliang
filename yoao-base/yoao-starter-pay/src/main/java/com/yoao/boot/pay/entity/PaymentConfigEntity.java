package com.yoao.boot.pay.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 支付信息配置表
 * </p>
 *
 * @author oy
 * @since 2021-01-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_payment_config")
@Tag(name = "PaymentConfigDO对象", description = "支付信息配置表")
public class PaymentConfigEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @Schema(description = "支付名称")
    @TableField(value = "name")
    private String name;

    @Schema(description = "字典支付方式,APP支付宝、微信公众号、微信小程序等")
    @TableField(value = "payment_mode_type")
    private String paymentModeType;

    @Schema(description = "字符集UTF-8")
    @TableField(value = "charset")
    private String charset;

    @Schema(description = "签名类型MD5")
    @TableField(value = "sign_type")
    private String signType;

    @Schema(description = "币种RMB")
    @TableField(value = "ccy")
    private String ccy;

    @Schema(description = "支付的商户号ID")
    @TableField(value = "mch_id")
    private String mchId;

    @Schema(description = "商户ID(或者微信公众号支付所对应的公众号ID)")
    @TableField(value = "app_id")
    private String appId;

    @Schema(description = "秘钥")
    @TableField(value = "app_key")
    private String appKey;

    @Schema(description = "支付网关地址")
    @TableField(value = "gw_url")
    private String gwUrl;

    @Schema(description = "退款网关地址")
    @TableField(value = "refund_url")
    private String refundUrl;

    @Schema(description = "notify_id验证链接")
    @TableField(value = "verify_url")
    private String verifyUrl;

    @Schema(description = "页面跳转同步通知页面路径")
    @TableField(value = "return_url")
    private String returnUrl;

    @Schema(description = "服务器异步通知页面路径")
    @TableField(value = "notify_url")
    private String notifyUrl;

    @Schema(description = "rsa验签，第三方公钥")
    @TableField(value = "public_key")
    private String publicKey;

    @Schema(description = "rsa签名私钥")
    @TableField(value = "private_key")
    private String privateKey;

    @Schema(description = "证书的本地路径")
    @TableField(value = "cert_path")
    private String certPath;

    @Schema(description = "证书的密码")
    @TableField(value = "cert_password")
    private String certPassword;

    @Schema(description = "其他非必填参数")
    @TableField(value = "extend_params")
    private String extendParams;

    @Schema(description = "微信商户证书路径")
    @TableField(value = "wx_shop_cert_path")
    private String wxShopCertPath;

    @Schema(description = "微信平台证书路径")
    @TableField(value = "wx_platform_cert_path")
    private String wxPlatformCertPath;

    @Schema(description = "微信商户私钥路径")
    @TableField(value = "wx_private_key_path")
    private String wxPrivateKeyPath;

    @Schema(description = "微信V3秘钥")
    @TableField(value = "wx_private_key_v3")
    private String wxPrivateKeyV3;

    @Schema(description = "支付宝应用公匙")
    @TableField(value = "ali_cert_path")
    private String aliCertPath;

    @Schema(description = "支付宝公匙")
    @TableField(value = "ali_public_cert_path")
    private String aliPublicCertPath;

    @Schema(description = "支付宝根公匙")
    @TableField(value = "ali_root_cert_path")
    private String aliRootCertPath;

    @Schema(description = "微信商户证书序列号")
    @TableField(value = "wx_shop_cert_serial_no")
    private String wxShopCertSerialNo;

    @Schema(description = "微信平台证书序列号")
    @TableField(value = "wx_platform_cert_serial_no")
    private String wxPlatformCertSerialNo;

    @Schema(description = "分账收款店铺编码")
    @TableField(value = "receiver_merchant_code")
    private String receiverMerchantCode;

    @Schema(description = "支付方式类别-比如微信支付分为APP")
    @TableField(value = "service_type")
    private String serviceType;

    @Schema(description = "字典进账账号")
    @TableField(value = "income_bank")
    private String incomeBank;

    @Schema(description = "关闭交易网关地址")
    @TableField(value = "close_url")
    private String closeUrl;

    @Schema(description = "支付图片")
    @TableField(value = "payment_logo")
    private String paymentLogo;


}
