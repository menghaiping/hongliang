package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * <p>
 * 展示类目关联接口
 * </p>
 *
 * @author myk
 * @since 2021-01-18
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "展示类目关联接口请求")
public class CheckConnectCategoryDisplayByContentReq extends BaseRequest {


    @Schema(description = "关联的类目配置Code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayConfigCode;

    @Schema(description = "关联的类目code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayCode;

    @Schema(description = "关联的类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String entityType;

    private List<ConnectCategoryDisplayByContentReqInfo> list;

}