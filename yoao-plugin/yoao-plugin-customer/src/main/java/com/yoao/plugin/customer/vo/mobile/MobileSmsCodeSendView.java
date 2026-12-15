package com.yoao.plugin.customer.vo.mobile;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Mobile SMS verification code send result")
public class MobileSmsCodeSendView {

    @Schema(description = "Phone number", example = "13800138000")
    private String phone;

    @Schema(description = "Expiration in minutes", example = "5")
    private long expireInMinutes;
}
