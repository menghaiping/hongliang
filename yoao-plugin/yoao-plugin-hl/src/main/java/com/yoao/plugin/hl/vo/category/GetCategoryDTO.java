package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 基础类目dto
 * </p>
 *
 * @author myk
 * @since 2021-01-05
 */
@Data
@Schema(description = "GetCategoryDTO")
public class GetCategoryDTO implements Serializable {
    private static final long serialVersionUID = -1695850022460957581L;

    @Schema(description = "code")
    private String code;

    @Schema(description = "类目配置编号")
    private String categoryConfigCode;

    @Schema(description = "平台商户编号")
    private String platformMerchantCode;
    @Schema(description = "平台商户名称")
    private String platformMerchantName;

    @Schema(description = "业务板块编号")
    private String businessSegmentCode;
    @Schema(description = "业务板块名称")
    private String businessSegmentName;

    @Schema(description = "类目名称")
    private String categoryName;

    @Schema(description = "是否有叶子节点")
    private String isLeaf;

    @Schema(description = "父编码")
    private String parentCode;

    @Schema(description = "图标")
    private String imgIcon;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    @Schema(description = "子类目")
    private List<GetCategoryDTO> children;


}
