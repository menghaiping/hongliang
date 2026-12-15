package com.yoao.plugin.system.dto;

import com.yoao.boot.common.IdRequest;
import com.yoao.boot.validation.FlagValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 状态update请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "状态更新请求")
public class StatusUpdateRequest extends IdRequest {

    /**
     * 状态。
     */
    @NotNull
    @FlagValue
    @Schema(description = "状态，0禁用，1启用", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;
}
