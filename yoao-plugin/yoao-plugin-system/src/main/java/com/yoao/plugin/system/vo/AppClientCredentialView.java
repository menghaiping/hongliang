package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 应用客户端credential视图对象。
 */
@Data
@AllArgsConstructor
@Schema(description = "应用客户端凭证")
public class AppClientCredentialView {

    /**
     * ID。
     */
    @Schema(description = "应用客户端ID", example = "1")
    private Long id;

    /**
     * ID。
     */
    @Schema(description = "应用ID", example = "app_demo")
    private String appId;

    /**
     * 。
     */
    @Schema(description = "应用密钥", example = "3Aad89XyPq12mN7Z")
    private String appSecret;
}
