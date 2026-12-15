package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 基础信息
 * </p>
 *
 * @author myk
 * @since 2021-05-18
 */

@Schema(description = "基础信息")
@Data
public class GetCategoryListDTO implements Serializable {

    protected static final long serialVersionUID = -8494107207564782641L;

    @Schema(description = "id")
    private Long id;

    @Schema(description = "类目编号")
    private String code;

    @Schema(description = "类目名称")
    private String categoryName;

    @Schema(description = "类目路径名称")
    private String pathName;

    @Schema(description = "父code")
    private String parentCode;
}
