package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "SMS verification code send result")
public class SmsCodeSendResponse {

    @Schema(description = "Phone number", example = "13800138000")
    private String phone;

    @Schema(description = "Expiration in minutes", example = "5")
    private long expireInMinutes;
}
