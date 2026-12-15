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
 * @since 2020-12-21
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "展示类目关联接口请求")
public class ConnectCategoryDisplayByContentReq extends BaseRequest {

    @Schema(description = "关联的类目code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayCode;

    @Schema(description = "关联的类型,父code:1202012081414008888841600", requiredMode = Schema.RequiredMode.REQUIRED)
    private String entityType;


    @Schema(description = "有冲突的code")
    private List<String> codeList;


    @Schema(description = "关联的code")
    private List<ConnectCategoryDisplayByContentReqInfo> list;
}