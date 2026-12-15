package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.FlagValue;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 组织save请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "组织保存请求")
public class OrgSaveRequest extends BaseRequest {

    /**
     * ID。
     */
    @IdValue
    @Schema(description = "组织ID，更新时必填", example = "1")
    private Long id;

    /**
     * 父级ID。
     */
    @Schema(description = "父级组织ID", example = "0", defaultValue = "0")
    private Long parentId = 0L;

    /**
     * 名称。
     */
    @NotBlank
    @Schema(description = "组织名称", example = "总部", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /**
     * 排序值。
     */
    @Schema(description = "排序值", example = "0", defaultValue = "0")
    private Integer sortOrder = 0;

    /**
     * 状态。
     */
    @FlagValue
    @Schema(description = "状态，0停用，1启用", example = "1", defaultValue = "1")
    private Integer status = 1;

    /**
     * 备注。
     */
    @Schema(description = "备注", example = "一级组织")
    private String remark;

    @Schema(description = "省", example = "湖北省")
    private String province;

    @Schema(description = "市", example = "武汉市")
    private String city;

    @Schema(description = "区", example = "洪山区")
    private String district;

    @Schema(description = "详细地址", example = "珞喻路 1 号")
    private String detailAddress;

    @Schema(description = "经纬度，格式为“纬度, 经度”", example = "30.5079, 114.3972")
    private String coordinates;

    @Schema(description = "是否是校区", example = "yes_no_yes")
    private String isCampus;
}
