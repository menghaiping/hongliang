package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 获取类目配置
 * </p>
 *
 * @author myk
 * @since 2021-05-10
 */

@EqualsAndHashCode(callSuper = true)
@Schema(description = "获取类目配置")
@Data
public class GetCategoryConfigListReq extends BaseRequest {

    @Schema(description = "类型,字典,父code:1202012111005038888092276", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    @Schema(description = "展示类目配置code,获取当前类目可关联类型,数据校验")
    private String categoryDisplayConfigCode;

    @Schema(description = "基础/展示 类目配置code ,去重用  类目选择其他类目时不显示自己")
    private String distinctCode;

    @Schema(description = "类目类型,字典:父code:1202012081414008888841600")
    private String categoryType;

    /**
     * 1.type 获取所有  用type 来区分是基础类目还是展示类目
     * 2.distinctCode 去重, 在查询其他类目的时候  不显示自己本身,  关联其他类目时
     * 3.categoryDisplayConfigCode 展示类目关联其他类目的时候用来查询自己的范围  所显示的类目配置
     * 4.categoryType,  在没有展示配置code时使用,直接查找包含此类型的类目配置
     */

}