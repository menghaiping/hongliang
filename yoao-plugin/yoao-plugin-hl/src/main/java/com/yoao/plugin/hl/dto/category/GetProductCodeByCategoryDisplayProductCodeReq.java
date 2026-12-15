package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * <p>
 * 根据类目配置code获取所有的关联内容的code
 * </p>
 *
 * @author myk
 * @since 2021-07-12
 */

@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Data
@Tag(name = "根据类目配置code获取所有的关联内容的code")
public class GetProductCodeByCategoryDisplayProductCodeReq extends BaseRequest {
    protected static final long serialVersionUID = 202107121105L;

    @Schema(description = "类目节点code")
    private String categoryDisplayCode;
    @Schema(description = "类目配置code")
    private String categoryDisplayConfigCode;

}
