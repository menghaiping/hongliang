package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 新增展示类目
 * </p>
 *
 * @author myk
 * @since 2020-12-08
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "新增展示类目请求")
public class AddCategoryDisplayReq extends BaseRequest {

    @Schema(description = "基础类目配置code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayConfigCode;

    @Schema(description = "类目名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryName;

    @Schema(description = "父类code，第一条没有就传“0”", requiredMode = Schema.RequiredMode.REQUIRED)
    private String parentCode;

    @Schema(description = "图标")
    private String imgIcon;


}