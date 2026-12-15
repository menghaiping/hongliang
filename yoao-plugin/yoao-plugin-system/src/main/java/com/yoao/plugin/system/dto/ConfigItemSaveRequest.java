package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.CodeValue;
import com.yoao.boot.validation.FlagValue;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 配置项save请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "热刷新配置保存请求")
public class ConfigItemSaveRequest extends BaseRequest {

    /**
     * ID。
     */
    @IdValue
    @Schema(description = "配置ID，更新时必填", example = "1")
    private Long id;

    /**
     * 配置键。
     */
    @NotBlank
    @CodeValue
    @Schema(description = "配置键", example = "auth.sms-code.ttl-minutes", requiredMode = Schema.RequiredMode.REQUIRED)
    private String configKey;

    /**
     * 配置名称。
     */
    @NotBlank
    @Schema(description = "配置名称", example = "短信验证码有效期", requiredMode = Schema.RequiredMode.REQUIRED)
    private String configName;

    /**
     * 配置值。
     */
    @NotBlank
    @Schema(description = "配置值", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
    private String configValue;

    /**
     * 值类型。
     */
    @Schema(description = "值类型", example = "long", defaultValue = "string")
    private String valueType = "string";

    /**
     * 状态。
     */
    @FlagValue
    @Schema(description = "状态，0停用，1启用", example = "1", defaultValue = "1")
    private Integer status = 1;

    /**
     * 是否支持热刷新。
     */
    @FlagValue
    @Schema(description = "是否支持热刷新，0否，1是", example = "1", defaultValue = "0")
    private Integer hotRefresh = 0;

    /**
     * 备注。
     */
    @Schema(description = "备注", example = "登录模块配置")
    private String remark;
}
