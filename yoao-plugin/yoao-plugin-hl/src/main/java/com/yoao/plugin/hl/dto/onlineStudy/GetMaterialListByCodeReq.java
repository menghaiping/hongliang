package com.yoao.plugin.hl.dto.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import com.yoao.boot.common.PageRequest;

import jakarta.validation.constraints.NotBlank;

/**
 * <p>
 * 素材管理 - 素材列表（分页）
 * </p>
 *
 * @author tdd
 * @since 2026-10-20
 */
@Data
@Tag(name= "素材管理 - 素材列表分页查询")
public class GetMaterialListByCodeReq extends PageRequest {

    @Schema(description = "节点code，查询直接挂在该节点下的素材", required = true)
    @NotBlank(message = "节点code不能为空")
    private String code;

    @Schema(description = "素材名称，模糊搜索")
    private String categoryName;
}
