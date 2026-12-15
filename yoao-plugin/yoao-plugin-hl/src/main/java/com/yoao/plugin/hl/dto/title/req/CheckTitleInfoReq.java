package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-19 17:59
 **/
@Schema(description = "查看试题请求参数")
@Data
public class CheckTitleInfoReq extends BaseRequest {
    private static final long serialVersionUID = -8179378587596478938L;
    @Schema(description = "试题编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String titleCode;
    @Schema(description = "试卷编码")
    private String paperCode;
}
