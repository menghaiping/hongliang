package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 素材管理 - 树状图节点
 * </p>
 *
 * @author tdd
 * @since 2026-10-19
 */
@Data
@Schema(description = "素材管理 - 树状图节点")
public class MaterialManagementTreeResp {

    @Schema(description = "编码")
    private String code;

    @Schema(description = "类目/素材名称")
    private String categoryName;

    @Schema(description = "层级拼接字符串")
    private String treeEncode;

    @Schema(description = "1表示叶子节点,0表示有子节点")
    private String isLeaf;

    @Schema(description = "父编码")
    private String parentCode;

    @Schema(description = "类目名称>拼接")
    private String pathName;

    @Schema(description = "类目id逗号拼接")
    private String pathId;

    @Schema(description = "正片资源")
    private String positiveMedia;

    @Schema(description = "音视频时长(秒)")
    private Long mediaTime;

    @Schema(description = "资源类型")
    private String mediaType;

    @Schema(description = "字典默认显示类型，同字典资源类型音频、视频")
    private String defaultPlay;

    @Schema(description = "字典资源存储类型，链接、videoId")
    private String mediaResourceType;

    @Schema(description = "子节点")
    private List<MaterialManagementTreeResp> children;
}
