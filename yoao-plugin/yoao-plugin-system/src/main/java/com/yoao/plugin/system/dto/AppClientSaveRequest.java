package com.yoao.plugin.system.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.CodeListValue;
import com.yoao.boot.validation.CodeValue;
import com.yoao.boot.validation.FlagValue;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 应用客户端save请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "应用客户端保存请求")
public class AppClientSaveRequest extends BaseRequest {

    /**
     * ID。
     */
    @IdValue
    @Schema(description = "应用客户端ID，更新时必填", example = "1")
    private Long id;

    /**
     * app名称。
     */
    @NotBlank(message = "应用名称不能为空")
    @Schema(description = "应用名称", example = "巡检小程序", requiredMode = Schema.RequiredMode.REQUIRED)
    private String appName;

    /**
     * 类型。
     */
    @Schema(description = "客户端类型", example = "mobile", defaultValue = "mobile")
    private String clientType = "mobile";

    /**
     * 用户编码。
     */
    @CodeValue
    @Schema(description = "Associated user code", example = "100000000000000001")
    private String userCode;

    /**
     * 状态。
     */
    @FlagValue
    @Schema(description = "状态，0停用，1启用", example = "1", defaultValue = "1")
    private Integer status = 1;

    /**
     * 令牌有效期分钟数。
     */
    @Min(value = 0, message = "令牌有效期不能小于0")
    @Schema(description = "令牌有效期，单位分钟", example = "120")
    private Long tokenTtlMinutes;

    /**
     * 过期at。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Application expire time. Empty means never expires", example = "2026-12-31 23:59:59")
    private LocalDateTime expireAt;

    /**
     * 备注。
     */
    @Schema(description = "备注", example = "用于移动端接口调用")
    private String remark;

    /**
     * ??????。
     */
    @CodeListValue
    @Schema(description = "权限编码列表")
    private List<String> permissionCodes;
}
