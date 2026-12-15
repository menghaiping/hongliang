package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 类目产品列表
 * </p>
 *
 * @author myk
 * @since 2021-01-21
 */

@Data
@Schema(description = "CategoryDisplayProductDTO")
public class CategoryDisplayProductDTO implements Serializable {
    private static final long serialVersionUID = 1L;


    @Schema(description = "产品编号")
    private String productCode;

    @Schema(description = "字典订单产品类型code如线下课程，线上课程")
    private String productType;

    @Schema(description = "类目编号")
    private String categoryDisplayCode;

    @Schema(description = "层级拼接字符串")
    private String treeEncode;

    @Schema(description = "内容排序序号")
    private Integer sortNo;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;


}
