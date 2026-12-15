package com.yoao.plugin.system.dto;

import com.yoao.boot.common.PageRequest;
import com.yoao.boot.validation.FlagValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 应用客户端请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "应用客户端分页查询请求")
public class AppClientPageRequest extends PageRequest {

    /**
     * ID。
     */
    @Schema(description = "应用ID", example = "app_demo")
    private String appId;

    /**
     * app名称。
     */
    @Schema(description = "应用名称", example = "演示应用")
    private String appName;

    /**
     * 状态。
     */
    @FlagValue
    @Schema(description = "状态，0停用，1启用", example = "1")
    private Integer status;
}
