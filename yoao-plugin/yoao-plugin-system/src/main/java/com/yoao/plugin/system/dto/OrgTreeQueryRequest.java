package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.FlagValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 组织treequery请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "组织树查询请求")
public class OrgTreeQueryRequest extends BaseRequest {

    /**
     * 状态。
     */
    @FlagValue
    @Schema(description = "状态，0停用，1启用", example = "1")
    private Integer status;

    /**
     * 名称。
     */
    @Schema(description = "组织名称", example = "总部")
    private String name;

    @Schema(description = "是否是校区", example = "yes_no_yes")
    private String isCampus;
}
