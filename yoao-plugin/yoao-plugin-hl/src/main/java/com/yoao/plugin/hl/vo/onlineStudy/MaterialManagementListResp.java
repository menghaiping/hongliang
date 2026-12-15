package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 素材管理 - 素材列表
 * </p>
 *
 * @author tdd
 * @since 2026-10-20
 */
@Data
@Schema(description = "素材管理 - 素材列表")
public class MaterialManagementListResp {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "素材编码")
    private String code;

    @Schema(description = "父编码")
    private String parentCode;

    @Schema(description = "素材名称")
    private String categoryName;

    @Schema(description = "图片/正片资源")
    private String positiveMedia;

    @Schema(description = "资源类型")
    private String mediaType;

    @Schema(description = "音视频时长(秒)")
    private Long mediaTime;

    @Schema(description = "字典默认显示类型，同字典资源类型音频、视频")
    private String defaultPlay;

    @Schema(description = "字典资源存储类型，链接、videoId")
    private String mediaResourceType;

    @Schema(description = "所属层级，类目名称>拼接")
    private String pathName;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;

    @Schema(description = "封面图")
    private String coverImg;
}
