package com.yoao.plugin.customer.dto.mobile;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "移动端短信验证码登录请求")
public class MobileSmsCodeLoginRequest extends BaseRequest {

    @NotBlank
    @Schema(description = "手机号", example = "13800138000", requiredMode = Schema.RequiredMode.REQUIRED)
    private String phone;

    @NotBlank
    @Schema(description = "验证码", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "来源", example = "app")
    private String source;

    @Schema(description = "分享人客户编码(来自分享链接时传入)")
    private String sharerCustomerCode;
}