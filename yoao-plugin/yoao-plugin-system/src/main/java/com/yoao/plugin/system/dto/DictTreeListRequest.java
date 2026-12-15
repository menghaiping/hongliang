package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.FlagValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "字典树列表查询请求")
public class DictTreeListRequest extends BaseRequest {

    @FlagValue
    @Schema(description = "状态，0 停用，1 启用", example = "1")
    private Integer status;
}
