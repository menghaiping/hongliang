package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 复制展示类目
 * </p>
 *
 * @author myk
 * @since 2020-12-11
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "复制展示类目请求")
public class CopyCategoryDisplayReq extends BaseRequest {

    @Schema(description = "是否包含类目中关联内容: 1596682955895228010358", requiredMode = Schema.RequiredMode.REQUIRED)
    private String doesItContain;

    @Schema(description = "展示类目配置code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayConfigCode;

    @Schema(description = "名称,   如果不传给我 我就在后面加上副本")
    private String name;
}