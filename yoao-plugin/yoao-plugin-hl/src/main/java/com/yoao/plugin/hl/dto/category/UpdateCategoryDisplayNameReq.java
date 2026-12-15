package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 修改展示类目名称
 * </p>
 *
 * @author myk
 * @since 2020-12-08
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = "修改展示类目名称请求")
@Data
public class UpdateCategoryDisplayNameReq extends BaseRequest {

    @Schema(description = "基础类目code")
    private String code;

    @Schema(description = "基础类目名称")
    private String name;

    @Schema(description = "图标")
    private String imgIcon;
}