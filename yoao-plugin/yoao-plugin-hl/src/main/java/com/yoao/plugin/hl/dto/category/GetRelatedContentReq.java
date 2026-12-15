package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 关联内容下拉框
 * </p>
 *
 * @author myk
 * @since 2020-12-10
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "关联内容下拉框请求")
public class GetRelatedContentReq extends BaseRequest {
    @Schema(description = "展示类目配置code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayConfigCode;
}