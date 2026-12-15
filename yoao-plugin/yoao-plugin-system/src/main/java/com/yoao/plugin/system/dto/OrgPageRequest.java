package com.yoao.plugin.system.dto;

import com.yoao.boot.common.PageRequest;
import com.yoao.boot.validation.FlagValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "组织分页查询请求")
public class OrgPageRequest extends PageRequest {

    @FlagValue
    @Schema(description = "状态，0 停用，1 启用", example = "1")
    private Integer status;

    @Schema(description = "组织名称", example = "总部")
    private String name;
}
