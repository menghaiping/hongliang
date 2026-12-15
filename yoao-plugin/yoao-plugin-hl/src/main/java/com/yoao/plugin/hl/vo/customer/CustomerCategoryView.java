package com.yoao.plugin.hl.vo.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "客户分类视图")
public class CustomerCategoryView {

    @Schema(description = "分类编码", example = "code")
    private String categoryCode;

    @Schema(description = "分类名称", example = "categoryName")
    private String typeValue;


}
