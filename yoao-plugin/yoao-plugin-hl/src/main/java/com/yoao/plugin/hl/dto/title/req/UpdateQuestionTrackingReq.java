package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-02 13:18
 **/
@Schema(description = "修改问题跟踪请求参数")
@Data
public class UpdateQuestionTrackingReq extends BaseRequest {
    private static final long serialVersionUID = -6607186890980579414L;
    @Schema(description = "问题")
    private List<AddTrackingQuestion> addTrackingQuestions;
    @Schema(description = "问题跟踪code")
    private String questionTrackingCode;
    @Schema(description = "订单明细表编号(这个是课期的订单明细编号)")
    private String orderDtlLessonCode;
}
