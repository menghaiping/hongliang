package com.yoao.plugin.hl.vo.category;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 展示类目配置列表
 * </p>
 *
 * @author myk
 * @since 2020-12-07
 */

@EqualsAndHashCode(callSuper = true)
@Schema(description = "展示类目配置列表返回值")
@Data
public class GetCategoryDisplayConfigPageResp extends BaseVO {

    private static final long serialVersionUID = 1L;

    @Schema(description = "code")
    @TableField(value = "tcdc.code")
    private String code;

    @Schema(description = "分类名称")
    @TableField(value = "tcdc.name")
    private String name;

    @Schema(description = "字典类目级别值")
    @TableField(value = "tcdc.join_condition")
    private String joinCondition;

    @Schema(description = "字典类目级别名称")
    private String joinConditionName;

    @Schema(description = "字典状态")
    @TableField(value = "tcdc.status")
    private String status;

    @Schema(description = "字典状态")
    private String statusName;

    @Schema(description = "创建时间")
    @TableField(value = "tcdc.gmt_create")
    private LocalDateTime gmtCreate;

    @Schema(description = "展示类目组织范围")
    private List<CategoryDisplayBusinessSegmentScopeResp> businessSegmentScopeList;

    @Schema(description = "说明")
    private String describe;

    @Schema(description = "类目层级")
    private Integer categoryMaxLevel;

    @Schema(description = "字典类目级别 系统级、应用级")
    private String categoryModelType;

    @Schema(description = "字典类目级别名称")
    private String categoryModelTypeName;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    @Schema(description = "是否只能关联子节点")
    private String isJoinDirectory;

    @Schema(description = "是否只能关联子节点")
    private String isJoinDirectoryName;

    @Schema(description = "平台商户code")
    private String platformMerchantCode;

    @Schema(description = "平台商户名称")
    private String platformMerchantName;

}
