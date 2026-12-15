package com.yoao.plugin.hl.dto.category;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


/**
 * <p>
 * 展示类目关联接口
 * </p>
 *
 * @author myk
 * @since 2020-12-10
 */
@Data
@Schema(description = "展示类目关联接口请求具体参数")
public class ConnectCategoryDisplayByContentReqInfo {


    @Schema(description = "关联的内容id")
    private Long entityId;

    @Schema(description = "关联的内容code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String entityCode;

}