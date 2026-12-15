package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 展示类目重新同步基础类目查询商品code
 * </p>
 *
 * @author myk
 * @since 2021-04-07
 */

@Data
public class GetCategoryProductByCategoryResp implements Serializable {

    protected static final long serialVersionUID = -8494107207564782641L;

    @Schema(description = "code")
    private String code;

    @Schema(description = "业务类型,板块数据")
    private String type;

    @Schema(description = "排序")
    private Integer sortNo;

    @Schema(description = "类目code")
    private String categoryCode;


}
