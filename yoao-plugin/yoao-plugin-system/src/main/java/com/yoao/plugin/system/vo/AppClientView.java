package com.yoao.plugin.system.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 应用客户端视图对象。
 */
@Data
@Schema(description = "App client view")
public class AppClientView {

    /**
     * ID。
     */
    @Schema(description = "App client ID", example = "1")
    private Long id;

    /**
     * ID。
     */
    @Schema(description = "App ID", example = "app_demo")
    private String appId;

    /**
     * app名称。
     */
    @Schema(description = "App name", example = "Demo App")
    private String appName;

    /**
     * 类型。
     */
    @Schema(description = "Client type", example = "mobile")
    private String clientType;

    /**
     * 用户编码。
     */
    @Schema(description = "Associated user code", example = "100000000000000001")
    private String userCode;

    /**
     * 账号。
     */
    @Schema(description = "Associated account", example = "admin")
    private String account;

    /**
     * 状态。
     */
    @Schema(description = "Status", example = "1")
    private Integer status;

    /**
     * 令牌有效期分钟数。
     */
    @Schema(description = "Token ttl minutes", example = "120")
    private Long tokenTtlMinutes;

    /**
     * 过期at。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Application expire time. Empty means never expires")
    private LocalDateTime expireAt;

    /**
     * 。
     */
    @Schema(description = "Whether the application has expired", example = "false")
    private Boolean expired;

    /**
     * 备注。
     */
    @Schema(description = "Remark", example = "Used for mobile access")
    private String remark;

    /**
     * 创建at。
     */
    @Schema(description = "Created at")
    private LocalDateTime createTime;

    /**
     * ??????。
     */
    @Schema(description = "Permission code list")
    private List<String> permissionCodes;
}
