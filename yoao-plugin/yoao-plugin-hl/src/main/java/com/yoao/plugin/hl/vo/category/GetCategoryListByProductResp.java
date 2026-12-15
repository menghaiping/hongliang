package com.yoao.plugin.hl.vo.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 查询类目,列表结构,无递归,根据关联内容
 * </p>
 *
 * @author myk
 * @since 2021-05-19
 */

@EqualsAndHashCode(callSuper = true)
@Schema(description = "查询类目,列表结构,无递归,根据关联内容")
@Data
public class GetCategoryListByProductResp extends BaseRequest {

    @Schema(description = "code")
    private String code;

    @Schema(description = "类目名称")
    private String name;
}