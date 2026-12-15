package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 校验是否有排序
 * </p>
 *
 * @author myk
 * @since 2021-01-14
 */

@EqualsAndHashCode(callSuper = true)
@Schema(description = "校验是否有排序请求")
@Data
public class QuerySortSetReq extends BaseRequest {

    @Schema(description = "展示类目code")
    private String categoryDisplayCode;

    @Schema(description = "排序字段")
    private Integer sortNo;
}