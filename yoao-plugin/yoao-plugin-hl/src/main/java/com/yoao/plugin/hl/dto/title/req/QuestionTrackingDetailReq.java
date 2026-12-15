package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-02 14:41
 **/
@Schema(description = "问题跟踪详情请求参数")
@Data
public class QuestionTrackingDetailReq extends BaseRequest {
    private static final long serialVersionUID = -5176463057630709787L;
    @Schema(description = "问题跟踪编码")
    private String questionTrackingCode;
}
