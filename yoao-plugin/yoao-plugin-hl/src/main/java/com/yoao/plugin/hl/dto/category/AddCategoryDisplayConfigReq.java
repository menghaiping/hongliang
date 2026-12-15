package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * <p>
 * 新增基础类目
 * </p>
 *
 * @author myk
 * @since 2020-12-07
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "新增基础类目请求")
public class AddCategoryDisplayConfigReq extends BaseRequest {


    @Schema(description = "分类名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "说明")
    private String describe;

    @Schema(description = "类目层级", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer categoryMaxLevel;

    @Schema(description = "字典类目级别值", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryModelType;

    @Schema(description = "内容关联方式，单处关联，多处关联", requiredMode = Schema.RequiredMode.REQUIRED)
    private String joinCondition;

    @Schema(description = "字典状态", requiredMode = Schema.RequiredMode.REQUIRED)
    private String status;

    @Schema(description = "是否只能关联叶子节点")
    private String isJoinDirectory;

    @Schema(description = "类目类型,字典:116339500412728888260099")
    private String categoryBizType;

    @Schema(description = "内容关联范围，单课，组合课，专栏，线上....", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> entityScopeList;


}