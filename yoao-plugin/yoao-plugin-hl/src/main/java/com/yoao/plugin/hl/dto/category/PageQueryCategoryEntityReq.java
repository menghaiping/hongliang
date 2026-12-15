package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 分页查询当前类目关联的所有实体
 * </p>
 *
 * @author myk
 * @since 2021-01-20
 */

@EqualsAndHashCode(callSuper = true)
@Schema(description = "分页查询当前类目关联的所有实体请求")
@Data
public class PageQueryCategoryEntityReq extends PageRequest {

    @Schema(description = "展示类目code")
    private String categoryCode;


    @Schema(description = "被关联的产品code")
    private String productCode;

    @Schema(description = "产品的类型")
    private String productType;

    @Schema(description = "类目配置code")
    private String categoryDisplayConfigCode;


}