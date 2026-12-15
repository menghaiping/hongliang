package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 查询关联内容列表
 * </p>
 *
 * @author myk
 * @since 2020-11-30
 */
@EqualsAndHashCode(callSuper = true)
@Tag(name = "查询关联内容列表")
@Data
public class GetCategoryAssociationListReq extends PageRequest {


    @Schema(description = "类目code")
    private String categoryCode;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "类目类别", required = true)
    private String categoryType;

    @Schema(description = "关联产品code")
    private String productCode;


}
