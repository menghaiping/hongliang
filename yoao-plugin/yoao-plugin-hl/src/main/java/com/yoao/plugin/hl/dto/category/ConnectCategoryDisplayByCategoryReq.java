package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * <p>
 * 关联类目
 * </p>
 *
 * @author myk
 * @since 2020-12-11
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "关联类目请求")
public class ConnectCategoryDisplayByCategoryReq extends BaseRequest {


    @Schema(description = "关联方 类目code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayCode;

    @Schema(description = "被关联方 类目code")
    private List<ConnectCategoryDisplayByCategoryReqInfo> list;

}