package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 展示类目配置DTO
 * </p>
 *
 * @author myk
 * @since 2020-12-07
 */
@Data
@Schema(description = "CategoryDisplayConfigDTO")
public class CategoryDisplayConfigDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    @Schema(description = "id")
    private Long id;
    @Schema(description = "code")
    private String code;

    @Schema(description = "展示分类名称")
    private String name;

    @Schema(description = "说明")
    private String describe;

    @Schema(description = "类目层级")
    private Integer categoryMaxLevel;

    @Schema(description = "字典类目级别 系统级、应用级")
    private String categoryModelType;

    @Schema(description = "字典类目级别名称")
    private String categoryModelTypeName;

    @Schema(description = "字典内容关联方式单处关联、多处关联")
    private String joinCondition;

    @Schema(description = "字典内容关联方式单处关联、多处关联")
    private String joinConditionName;

    @Schema(description = "字典状态")
    private String status;

    @Schema(description = "字典状态名称")
    private String statusName;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;


    @Schema(description = "是否只能关联子节点")
    private String isJoinDirectory;

    @Schema(description = "是否只能关联子节点")
    private String isJoinDirectoryName;

/*
    @Schema(description = "平台商户code")
    private String platformMerchantCode;
*/

    @Schema(description = "类目业务类型")
    private String categoryBizType;

/*
    @Schema(description = "平台商户名称")
    private String platformMerchantName;
*/

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

/*
    @Schema(description = "展示类目组织范围")
    private List<CategoryDisplayBusinessSegmentScopeDTO> businessSegmentScopeList;
*/


    @Schema(description = "展示类目内容关联范围")
    private List<CategoryDisplayEntityScopeDTO> entityScopeList;


}
