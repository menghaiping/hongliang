package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 基础类目配置 dto
 * </p>
 *
 * @author myk
 * @since 2020-11-24
 */
@Data
@Schema(description = "CategoryConfigPageDTO")
public class CategoryConfigDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "id")
    private Long id;

    @Schema(description = "code")
    private String code;


    @Schema(description = "平台商户编号")
    private String platformMerchantCode;
    @Schema(description = "平台商户Name")
    private String platformMerchantName;

    @Schema(description = "业务板块编号")
    private String businessSegmentCode;
    @Schema(description = "业务板块name")
    private String businessSegmentName;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "说明")
    private String describe;

    @Schema(description = "字典类目类别")
    private String categoryType;

    @Schema(description = "字典类目名称")
    private String categoryTypeName;

    @Schema(description = "类目层级")
    private Integer categoryMaxLevel;

    @Schema(description = "字典类目级别值")
    private String categoryModelType;

    @Schema(description = "字典类目级别名称")
    private String categoryModelTypeName;

    @Schema(description = "字典状态")
    private String status;

    @Schema(description = "字典状态")
    private String statusName;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;

    @Schema(description = "修改时间")
    private LocalDateTime gmtModified;

    @Schema(description = "是否只能关联叶子节点")
    private String isJoinDirectory;

    @Schema(description = "是否只能关联叶子节点")
    private String isJoinDirectoryName;

}
