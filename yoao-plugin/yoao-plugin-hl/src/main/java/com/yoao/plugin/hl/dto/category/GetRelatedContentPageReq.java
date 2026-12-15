package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 关联内容列表接口
 * </p>
 *
 * @author myk
 * @since 2020-12-11
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "关联内容列表接口请求")
public class GetRelatedContentPageReq extends PageRequest {

    @Schema(description = "展示类目配置的code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayConfigCode;


    @Schema(description = "线上课程/线下课程 名称，搜索条件")
    private String name;


    @Schema(description = "线上课程/线下课程 code，搜索条件")
    private String code;

    @Schema(description = "展示类目的code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayCode;

    @Schema(description = "下拉框的code  线下课程/线上课程.......", requiredMode = Schema.RequiredMode.REQUIRED)
    private String entityType;
}