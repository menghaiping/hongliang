package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.FlagValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Menu tree query request")
public class MenuTreeQueryRequest extends BaseRequest {

    @FlagValue
    @Schema(description = "Status", example = "1")
    private Integer status;

    @Schema(description = "Menu name", example = "System")
    private String name;
}