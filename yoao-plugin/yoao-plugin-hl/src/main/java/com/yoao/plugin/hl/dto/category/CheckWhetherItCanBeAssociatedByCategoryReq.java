package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * <p>
 * 关联类目校验是否能够关联
 * </p>
 *
 * @author myk
 * @since 2021-01-07
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "关联类目 时候校验是否能够关联请求")
public class CheckWhetherItCanBeAssociatedByCategoryReq extends BaseRequest {
    @Schema(description = "关联方 类目配置code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayConfigCode;

    @Schema(description = "被关联方 类目code", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> categoryDisplayPassiveCodeList;

    @Schema(description = "关联方 类目code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayCode;
}