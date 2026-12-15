package com.yoao.plugin.customer.vo.mobile;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "移动端客户信息")
public class MobileCustomerProfileView {

    @Schema(description = "客户ID", example = "1")
    private Long customerId;

    @Schema(description = "客户编码", example = "customer_001")
    private String customerCode;

    @Schema(description = "Customer subscription ID", example = "1")
    private Long customerSubscribeId;

    @Schema(description = "Customer subscription code", example = "subscription_001")
    private String customerSubscribeCode;

    @Schema(description = "姓名", example = "张三")
    private String name;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "微信 openid")
    private String openid;

    @Schema(description = "微信 unionId")
    private String unionId;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像地址")
    private String avatarUrl;

    @Schema(description = "微信号")
    private String wechatNo;

    @Schema(description = "是否已授权手机号")
    private Boolean phoneAuthorized;

    @Schema(description = "登录来源")
    private String source;
}