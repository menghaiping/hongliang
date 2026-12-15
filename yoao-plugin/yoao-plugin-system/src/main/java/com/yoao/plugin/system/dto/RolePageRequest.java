package com.yoao.plugin.system.dto;

import com.yoao.boot.common.PageRequest;
import com.yoao.boot.validation.FlagValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Role page request")
public class RolePageRequest extends PageRequest {

    @Schema(description = "Role name", example = "admin-role")
    private String name;

    @FlagValue
    @Schema(description = "Status", example = "1")
    private Integer status;
}