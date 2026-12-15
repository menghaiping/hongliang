package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;


/**
 * <p>
 * 展示类目数据
 * </p >
 *
 * @author Marko
 * @since 2023-05-22
 */


@Schema(description = "获取商品基础信息，第一步")
@Data
public class GetGoodsCategoryListResp implements Serializable {
    protected static final long serialVersionUID = 20230522095157L;

    @Schema(description = "productCode")
    private String productCode;

    @Schema(description = "code")
    private String categoryCode;

    @Schema(description = "类目名称")
    private String name;

    @Schema(description = "节点名称")
    private String pathName;

    @Schema(description = "categoryConfigCode")
    private String categoryConfigCode;

    @Schema(description = "类目配置名称")
    private String categoryConfigName;

}
