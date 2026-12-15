package com.yoao.plugin.system.dto;

import com.yoao.boot.common.CodeListRequest;
import com.yoao.boot.validation.FlagValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典子节点批量query请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "字典子节点批量查询请求")
public class DictChildrenBatchQueryRequest extends CodeListRequest {

    /**
     * 状态。
     */
    @FlagValue
    @Schema(description = "状态，0禁用，1启用", example = "1")
    private Integer status;
}
