package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 素材管理 - 详情
 * </p>
 *
 * @author tdd
 * @since 2026-10-19
 */
@Data
@Schema(description = "素材管理 - 详情")
public class GetMaterialManagementResp {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "code")
    private String code;

    @Schema(description = "类目名称/素材名称")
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

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;

    @Schema(description = "最后操作时间")
    private LocalDateTime gmtModified;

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

    @Schema(description = "封面图")
    private String coverImg;
}
