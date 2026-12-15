package com.yoao.plugin.system.dto;

import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.validation.FlagValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典数据下拉框查询请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "字典数据下拉框查询请求")
public class DictSelectRequest extends CodeRequest {

    /**
     * 状态。
     */
    @FlagValue
    @Schema(description = "状态，0禁用，1启用，不传默认只查启用项", example = "1")
    private Integer status;
}