package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 基础类目
 *
 * @Author YHB
 * @Date 2023/6/2 11:04
 **/
@Data
@Schema(description = "GetCategoryAndBelongTeamDTO")
public class GetCategoryAndBelongTeamDTO implements Serializable {

    private static final long serialVersionUID = -789875109022956059L;

    private Long id;

    @Schema(description = "code")
    private String code;

    @Schema(description = "类目配置编号")
    private String categoryConfigCode;

    @Schema(description = "商户code")
    private String platformMerchantCode;

    @Schema(description = "类目名称")
    private String categoryName;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "是否有叶子节点")
    private String isLeaf;

    @Schema(description = "父编码")
    private String parentCode;

    @Schema(description = "类目名称>拼接")
    private String pathName;

    @Schema(description = "图标")
    private String imgIcon;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    @Schema(description = "基础类目归属团队;父:116855842857548888108187")
    private List<String> categoryBelongTeamList;

    @Schema(description = "需要资质数量")
    private Integer qualificationNum;
}
