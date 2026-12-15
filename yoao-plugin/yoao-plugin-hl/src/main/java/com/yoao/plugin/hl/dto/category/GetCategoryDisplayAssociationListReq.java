package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 展示类目关联列表
 * </p>
 *
 * @author myk
 * @since 2020-12-09
 */

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "展示类目关联列表请求")
public class GetCategoryDisplayAssociationListReq extends PageRequest {

    @Schema(description = "展示类目配置code")
    private String categoryDisplayConfigCode;

    @Schema(description = "展示类目code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayCode;

    @Schema(description = "类目全路径名称")
    private String entityPathName;

    @Schema(description = "类目产品code")
    private String entityCode;

}