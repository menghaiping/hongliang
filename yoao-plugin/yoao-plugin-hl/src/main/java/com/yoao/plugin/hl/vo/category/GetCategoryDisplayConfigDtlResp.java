package com.yoao.plugin.hl.vo.category;

import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 获取展示类目配置详情
 * </p>
 *
 * @author myk
 * @since 2020-12-08
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = "获取展示类目配置详情返回值")
@Data
public class GetCategoryDisplayConfigDtlResp extends BaseVO {

    @Schema(description = "code")
    private String code;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "说明")
    private String describe;

    @Schema(description = "类目层次")
    private Integer categoryMaxLevel;

    @Schema(description = "关联方式 单处关联 多处关联")
    private String joinCondition;

    @Schema(description = "关联方式")
    private String joinConditionName;

    @Schema(description = "字典状态")
    private String status;

    @Schema(description = "字典类目级别 系统级、应用级")
    private String categoryModelType;

    @Schema(description = "字典类目级别名称")
    private String categoryModelTypeName;

    @Schema(description = "字典状态")
    private String statusName;

    @Schema(description = "是否只能关联子节点")
    private String isJoinDirectory;

    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;

    @Schema(description = "类目业务类型")
    private String categoryBizType;

    @Schema(description = "类目业务类型名称")
    private String categoryBizTypeName;
    
    @Schema(description = "类目范围")
    private List<CategoryDisplayEntityScopeResp> entityScopeList;

}
