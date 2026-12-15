package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 配置项视图对象。
 */
@Data
@Schema(description = "热刷新配置")
public class ConfigItemView {

    /**
     * ID。
     */
    @Schema(description = "配置ID", example = "1")
    private Long id;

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
     * 配置值。
     */
    @Schema(description = "配置值", example = "5")
    private String configValue;

    /**
     * 值类型。
     */
    @Schema(description = "值类型", example = "long")
    private String valueType;

    /**
     * 状态。
     */
    @Schema(description = "状态，0停用，1启用", example = "1")
    private Integer status;

    /**
     * 是否支持热刷新。
     */
    @Schema(description = "是否支持热刷新，0否，1是", example = "1")
    private Integer hotRefresh;

    /**
     * 备注。
     */
    @Schema(description = "备注", example = "登录配置")
    private String remark;

    /**
     * 创建at。
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
