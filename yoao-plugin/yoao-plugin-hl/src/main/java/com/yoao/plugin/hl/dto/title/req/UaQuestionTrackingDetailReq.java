package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-07 08:51
 **/
@Schema(description = "移动端问题详情请求参数")
@Data
public class UaQuestionTrackingDetailReq extends BaseRequest {
    private static final long serialVersionUID = -7466442781979148516L;
    @Schema(description = "问题跟踪code")
    private String questionTrackingCode;
}
