package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/10/22 15:18
 */
@Data
@Tag(name = "更新素材管理封面请求")
public class UpdateMaterialManagementCoverReq extends BaseRequest {
    @Schema(description = "素材编码")
    private String code;

    @Schema(description = "封面图")
    private String coverImg;
}
