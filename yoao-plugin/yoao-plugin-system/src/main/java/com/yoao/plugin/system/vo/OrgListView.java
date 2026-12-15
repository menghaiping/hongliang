package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "组织列表视图")
public class OrgListView {

    @Schema(description = "组织 ID", example = "1")
    private Long id;

    @Schema(description = "父级组织 ID", example = "0")
    private Long parentId;

    @Schema(description = "父级组织名称", example = "总部")
    private String parentName;

    @Schema(description = "组织编码", example = "head_office")
    private String code;

    @Schema(description = "组织树节点路径", example = "ROOT.SALES.")
    private String treeNode;

    @Schema(description = "组织名称", example = "技术部")
    private String name;

    @Schema(description = "排序值", example = "0")
    private Integer sortOrder;

    @Schema(description = "状态，0 停用，1 启用", example = "1")
    private Integer status;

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

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
