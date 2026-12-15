package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 根据类目配置code获取所有的关联内容的code和类型
 * </p>
 *
 * @author myk
 * @since 2021-08-02
 */

@Data
@Schema(description = "根据类目配置code获取所有的关联内容的code和类型")
public class GetProductCodeByCategoryDisplayConfigCodeResp implements Serializable {
    protected static final long serialVersionUID = 202108021724L;

    @Schema(description = "code")
    private String code;

    @Schema(description = "产品code")
    private String productCode;

    @Schema(description = "产品类型")
    private String productType;

    @Schema(description = "类目code")
    private String categoryDisplayCode;

}
