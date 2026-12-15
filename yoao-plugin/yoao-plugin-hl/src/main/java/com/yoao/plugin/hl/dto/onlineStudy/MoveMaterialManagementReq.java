package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 素材管理 - 迁移
 * </p>
 *
 * @author tdd
 * @since 2026-10-19
 */
@Data
@Schema(description = "素材管理 - 迁移")
public class MoveMaterialManagementReq extends BaseRequest {

    @Schema(description = "迁移类型：1-类目树迁移（单个），2-素材迁移（多个）", required = true, example = "1")
    @NotNull(message = "迁移类型不能为空")
    private Integer type;

    @Schema(description = "被迁移节点的code集合：类目树迁移传1个，素材迁移可传多个", required = true)
    private List<String> codeList;

    @Schema(description = "目标父级类目code，移动到一级类目时传空或DEFAULT_PARENT_CODE(0)")
    private String targetParentCode;

    @Schema(description = "操作人id")
    private Long userId;
}
