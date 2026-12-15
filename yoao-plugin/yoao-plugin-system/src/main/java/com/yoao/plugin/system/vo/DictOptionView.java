package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 字典数据下拉项视图对象。
 */
@Data
@Schema(description = "字典数据下拉项")
public class DictOptionView {

    /**
     * 字典编码。
     */
    @Schema(description = "字典编码", example = "100000000000000002")
    private String key;


    /**
     * 字典值。
     */
    @Schema(description = "字典值", example = "paid")
    private String value;

    /**
     * 排序值。
     */
    @Schema(description = "排序值", example = "0")
    private Integer sortKey;

}