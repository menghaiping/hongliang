package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-22 13:57
 **/
@Schema(description = "答卷详情请求参数")
@Data
public class AnswerPaperDetailReq extends BaseRequest {
    private static final long serialVersionUID = -5823351349255164343L;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
}
