package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-02 10:18
 **/
@Schema(description = "新建问题跟踪请求参数")
@Data
public class AddQuestionTrackingReq extends BaseRequest {
    private static final long serialVersionUID = -7698834388496868741L;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "客户Id", hidden = true)
    private Long customerUserId;
    @Schema(description = "问题")
    private List<AddTrackingQuestion> addTrackingQuestions;
    @Schema(description = "分享人编码 （邀请入口必传）")
    private String shareCustomerCode;
    @Schema(description = "分享人id （邀请入口必传）")
    private Long shareCustomerUserId;
    @Schema(description = "答题入口编码（直播入口、课期入口必传）")
    private String entranceCode;
    @Schema(description = "答题入口来源 父：117241388026158888999898", requiredMode = Schema.RequiredMode.REQUIRED)
    private String entranceSource;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "订单明细表编号(这个是课期的订单明细编号)")
    private String orderDtlLessonCode;

}
