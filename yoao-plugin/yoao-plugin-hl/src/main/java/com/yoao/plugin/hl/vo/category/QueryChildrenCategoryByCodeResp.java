package com.yoao.plugin.hl.vo.category;

import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 查询当前类目下所有的子类目
 * </p>
 *
 * @author myk
 * @since 2021-03-18
 */

@EqualsAndHashCode(callSuper = true)
@Schema(description = "基础类目,查询当前类目下所有的子类目")
@Data
public class QueryChildrenCategoryByCodeResp extends BaseVO {


    private static final long serialVersionUID = -123425412344321L;

    @Schema(description = "类目编号")
    private String code;

    @Schema(description = "类目名称")
    private String categoryName;

    @Schema(description = "类目路径名称")
    private String pathName;

    @Schema(description = "父code")
    private String parentCode;


}
