package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @author myk
 * @since 2022-03-16
 */

@Data
@Schema(description = "类目名称")
public class GetCategoryNameAndDisplayNameResp implements Serializable {
    protected static final long serialVersionUID = 202203161057L;

    @Schema(description = "类目code")
    private String code;

    @Schema(description = "类目名称")
    private String name;

    @Schema(description = "节点名称")
    private String pathName;
}