package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-03 09:05
 **/
@Schema(description = "本次得分请求参数")
@Data
public class ThisCustomerScoreReq extends BaseRequest {
    private static final long serialVersionUID = -3910291219082858433L;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷版本")
    private String paperVersionsCode;

}
