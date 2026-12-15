package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 展示类目根据类目code和entityType 查询当前类目下已关联的内容不包含已关联的类目
 * </p>
 *
 * @author myk
 * @since 2021-01-14
 */

@EqualsAndHashCode(callSuper = true)
@Schema(description = "展示类目根据类目code和entityType 查询当前类目下已关联的内容不包含已关联的类目 请求")
@Data
public class GetCategoryDisplayAssociationListByCategoryCodeAndTypeReq extends PageRequest {

    @Schema(description = "类目code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryCode;

    @Schema(description = "类目类型:1202012111005038888092276", requiredMode = Schema.RequiredMode.REQUIRED)
    private String entityType;

}