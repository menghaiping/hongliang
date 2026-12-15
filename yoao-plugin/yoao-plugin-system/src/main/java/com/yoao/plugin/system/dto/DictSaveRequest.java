package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.CodeValue;
import com.yoao.boot.validation.FlagValue;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典save请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "数据字典保存请求")
public class DictSaveRequest extends BaseRequest {

    /**
     * ID。
     */
    @IdValue
    @Schema(description = "字典ID，更新时必填", example = "1")
    private Long id;

    /**
     * 父级编码。
     */
    @CodeValue
    @Schema(description = "父级编码，根节点可为空", example = "100000000000000001")
    private String parentCode;

    /**
     * 名称。
     */
    @NotBlank
    @Schema(description = "字典名称", example = "订单状态", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /**
     * 值。
     */
    @Schema(description = "字典值", example = "paid")
    private String value;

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
     * 默认标记。
     */
    @FlagValue
    @Schema(description = "是否默认项，0否，1是", example = "0", defaultValue = "0")
    private Integer defaultFlag = 0;

    /**
     * cssclass。
     */
    @Schema(description = "样式类名", example = "success")
    private String cssClass;

    /**
     * 备注。
     */
    @Schema(description = "备注", example = "支付状态字典")
    private String remark;
}
