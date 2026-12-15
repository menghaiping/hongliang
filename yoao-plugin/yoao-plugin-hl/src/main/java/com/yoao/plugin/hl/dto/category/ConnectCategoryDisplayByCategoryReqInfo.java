package com.yoao.plugin.hl.dto.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 关联类目
 * </p>
 *
 * @author myk
 * @since 2020-12-11
 */
@Data
@Schema(description = "关联类目请求,被关联方")
public class ConnectCategoryDisplayByCategoryReqInfo implements Serializable {

    protected static final long serialVersionUID = -8494107207564782641L;


    @Schema(description = "关联类型，展示类目/基础类目", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;


}