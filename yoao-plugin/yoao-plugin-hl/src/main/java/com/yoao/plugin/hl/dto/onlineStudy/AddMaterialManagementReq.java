package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * <p>
 * 新增素材管理
 * </p>
 *
 * @author tdd
 * @since 2026-10-19
 */
@Data
@Schema(description = "素材管理 - 新增请求参数")
public class AddMaterialManagementReq extends BaseRequest {

    private static final long serialVersionUID = 1L;

    @Schema(description = "上级类目编码，新增一级类目时可不传或传0")
    private String parentCode;

    @Schema(description = "类目名称/素材名称", required = true)
    @NotBlank(message = "类目名称不能为空")
    private String categoryName;

    @Schema(description = "正片资源")
    private String positiveMedia;

    @Schema(description = "音视频时长(秒)")
    private Long mediaTime;

    @Schema(description = "资源类型,父：1202101271703258888390276")
    private String mediaType;

    @Schema(description = "字典默认显示类型，同字典资源类型音频、视频，父：1202101271703258888390276")
    private String defaultPlay;

    @Schema(description = "字典资源存储类型，链接、videoId，父：116280460480848888157423")
    private String mediaResourceType;

    @Schema(description = "封面图")
    private String coverImg;
}
