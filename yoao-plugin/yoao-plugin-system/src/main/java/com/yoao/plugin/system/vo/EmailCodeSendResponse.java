package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "邮箱验证码发送结果")
public class EmailCodeSendResponse {

    @Schema(description = "邮箱", example = "user@example.com")
    private String email;

    @Schema(description = "过期时间，单位分钟", example = "5")
    private long ttlMinutes;
}
