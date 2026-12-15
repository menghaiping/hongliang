package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/**
 * 组织treenode视图对象。
 */
@Data
@Schema(description = "组织树节点")
public class OrgTreeNode {

    /**
     * ID。
     */
    @Schema(description = "组织ID", example = "1")
    private Long id;

    @Schema(description = "组织编码", example = "1")
    private String code;

    @Schema(description = "组织树节点路径", example = "ROOT.SALES.")
    private String treeNode;

    /**
     * 父级ID。
     */
    @Schema(description = "父级组织ID", example = "0")
    private Long parentId;

    /**
     * 名称。
     */
    @Schema(description = "组织名称", example = "总部")
    private String name;

    /**
     * 排序值。
     */
    @Schema(description = "排序值", example = "0")
    private Integer sortOrder;

    /**
     * 状态。
     */
    @Schema(description = "状态，0停用，1启用", example = "1")
    private Integer status;

    /**
     * 备注。
     */
    @Schema(description = "备注", example = "一级组织")
    private String remark;

    @Schema(description = "省", example = "湖北省")
    private String province;

    @Schema(description = "市", example = "武汉市")
    private String city;

    @Schema(description = "区", example = "洪山区")
    private String district;

    @Schema(description = "详细地址", example = "珞喻路 1 号")
    private String detailAddress;

    @Schema(description = "经纬度，格式为“纬度, 经度”", example = "30.5079, 114.3972")
    private String coordinates;

    /**
     * 创建at。
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "是否是校区", example = "yes_no_yes")
    private String isCampus;

    /**
     * 子节点。
     */
    @Schema(description = "子节点")
    private List<OrgTreeNode> children = new ArrayList<OrgTreeNode>();
}
