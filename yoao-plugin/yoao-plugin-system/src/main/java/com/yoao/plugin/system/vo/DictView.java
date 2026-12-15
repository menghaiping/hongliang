package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/**
 * 字典视图对象。
 */
@Data
@Schema(description = "数据字典节点")
public class DictView {

    /**
     * ID。
     */
    @Schema(description = "字典ID", example = "1")
    private Long id;

    /**
     * 编码。
     */
    @Schema(description = "字典编码", example = "100000000000000001")
    private String code;

    /**
     * 父级编码。
     */
    @Schema(description = "父级编码", example = "100000000000000000")
    private String parentCode;

    /**
     * 名称。
     */
    @Schema(description = "字典名称", example = "支付状态")
    private String name;

    /**
     * 值。
     */
    @Schema(description = "字典值", example = "paid")
    private String value;

    /**
     * 排序值。
     */
    @Schema(description = "排序值", example = "0")
    private Integer sortOrder;

    /**
     * 状态。
     */
    @Schema(description = "状态，0停用，1启用", example = "1")
    private Integer status;

    /**
     * 默认标记。
     */
    @Schema(description = "是否默认项，0否，1是", example = "0")
    private Integer defaultFlag;

    /**
     * cssclass。
     */
    @Schema(description = "样式类名", example = "success")
    private String cssClass;

    /**
     * 备注。
     */
    @Schema(description = "备注", example = "支付相关字典")
    private String remark;

    /**
     * 创建at。
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 子节点。
     */
    @Schema(description = "子节点")
    private List<DictView> children = new ArrayList<DictView>();
}
