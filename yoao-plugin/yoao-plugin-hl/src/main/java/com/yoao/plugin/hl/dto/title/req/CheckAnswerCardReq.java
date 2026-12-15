package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-27 09:16
 **/
@Schema(description = "查看答题卡请求参数")
@Data
public class CheckAnswerCardReq extends BaseRequest {
    private static final long serialVersionUID = -3901916099436698932L;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷编码")
    private String paperVersionsCode;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
}
