package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-21 09:30
 **/
@Schema(description = "试卷详情请求参数")
@Data
public class GetPaperDetailReq extends BaseRequest {
    private static final long serialVersionUID = -5475015184646816859L;
    @Schema(description = "试卷编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String paperCode;
    @Schema(description = "试卷编码")
    private String paperVersionsCode;
}
