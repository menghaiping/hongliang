package com.yoao.plugin.customer.dto.customer;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.CodeValue;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户订阅保存请求")
public class CustomerSubscriptionSaveRequest extends BaseRequest {

    @IdValue
    @Schema(description = "订阅ID", example = "1")
    private Long id;

    @CodeValue
    @Schema(description = "客户编码", example = "customer_001")
    private String customerCode;

    @NotBlank
    @Schema(description = "提供方", example = "wechat", requiredMode = Schema.RequiredMode.REQUIRED)
    private String provider;

    @NotBlank
    @Schema(description = "平台", example = "wechat_mini_program", requiredMode = Schema.RequiredMode.REQUIRED)
    private String platform;

    @Schema(description = "来源", example = "miniapp")
    private String source;

    @NotBlank
    @Schema(description = "appId", example = "wx123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String appId;

    @NotBlank
    @Schema(description = "openid", example = "oAbc123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String openid;

    @Schema(description = "unionId", example = "union_123")
    private String unionId;

    @Schema(description = "昵称", example = "微信用户")
    private String nickname;

    @Schema(description = "头像地址")
    private String avatarUrl;

    @Schema(description = "账号标识，例如微信号", example = "wxid_demo")
    private String accountNo;

    @Schema(description = "手机号", example = "13800138000")
    private String phoneNumber;
}
