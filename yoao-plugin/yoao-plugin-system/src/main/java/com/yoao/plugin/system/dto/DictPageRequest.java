package com.yoao.plugin.system.dto;

import com.yoao.boot.common.PageRequest;
import com.yoao.boot.validation.FlagValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "数据字典分页查询请求")
public class DictPageRequest extends PageRequest {

    /**
     * 编码。
     */
    @Schema(description = "字典编码", example = "100000000000000001")
    private String code;

    /**
     * 名称。
     */
    @Schema(description = "字典名称", example = "系统配置")
    private String name;

    /**
     * 状态。
     */
    @FlagValue
    @Schema(description = "状态，0禁用，1启用", example = "1")
    private Integer status;
}
