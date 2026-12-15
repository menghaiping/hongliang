package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 获取展示类目列表时, 获取类目信息,包含基础类目和展示类目
 * </p>
 *
 * @author myk
 * @since 2021-05-10
 */

@Schema(description = "获取展示类目列表时, 获取类目信息")
@Data
public class GetCategoryDisplayAndCategoryInfoDTO implements Serializable {

    protected static final long serialVersionUID = -8494107207564782641L;

    @Schema(description = "类目code")
    private String code;


    @Schema(description = "类目名称")
    private String entityName;


    @Schema(description = "类目配置code")
    private String type;

    @Schema(description = "类目配置名称")
    private String typeName;

    @Schema(description = "类目配置状态")
    private String status;

}
