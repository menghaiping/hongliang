package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 设置排序
 * </p>
 *
 * @author myk
 * @since 2020-12-14
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = "设置排序请求")
@Data
public class UpdateSortReq extends BaseRequest {

    @Schema(description = "展示类目关联内容code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayEntityCode;

    @Schema(description = "排序字段")
    private Integer sortNo;


}