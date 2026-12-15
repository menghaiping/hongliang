package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 修改基础类目配置
 * </p>
 *
 * @author myk
 * @since 2020-12-07
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "修改基类目配置请求")
public class UpdateCategoryDisplayConfigReq extends BaseRequest {


    @Schema(description = "code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "说明")
    private String describe;

    @Schema(description = "字典内容关联方式单处关联、多处关联")
    private String joinCondition;

    @Schema(description = "类目层级", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer categoryMaxLevel;

    @Schema(description = "字典状态")
    private String status;

    @Schema(description = "是否只能关联叶子节点")
    private String isJoinDirectory;

}