package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "图形验证码")
public class CaptchaResponse {

    @Schema(description = "验证码标识")
    private String captchaId;

    @Schema(description = "PNG 图片 Data URL")
    private String image;

    @Schema(description = "有效期（秒）")
    private long expiresInSeconds;
}
