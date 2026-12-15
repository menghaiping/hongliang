package com.yoao.plugin.system.dto;

import com.yoao.boot.common.PageRequest;
import com.yoao.boot.validation.FlagValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 配置项请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "热刷新配置分页查询请求")
public class ConfigItemPageRequest extends PageRequest {

    /**
     * 配置键。
     */
    @Schema(description = "配置键", example = "auth.sms-code.ttl-minutes")
    private String configKey;

    /**
     * 配置名称。
     */
    @Schema(description = "配置名称", example = "短信验证码有效期")
    private String configName;

    /**
     * 状态。
     */
    @FlagValue
    @Schema(description = "状态，0禁用，1启用", example = "1")
    private Integer status;
}
