package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * <p>
 * 修改素材管理
 * </p>
 *
 * @author tdd
 * @since 2026-10-19
 */
@Data
@Schema(description = "素材管理 - 修改请求参数")
public class UpdateMaterialManagementReq extends BaseRequest {

    private static final long serialVersionUID = 1L;

    @Schema(description = "编码", required = true)
    @NotBlank(message = "编码不能为空")
    private String code;

    @Schema(description = "类目名称/素材名称", required = true)
    @NotBlank(message = "类目名称不能为空")
    private String categoryName;
}
