package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/5 16:14
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-11-05 16:14
 **/
@Schema(description = "校验客户是否拥有问题跟踪请求参数")
@Data
public class CheckCustomerIsHaveQuestionTrackingReq extends BaseRequest {
    private static final long serialVersionUID = -7332341093348380454L;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "答题入口编码（直播入口、课期入口必传）")
    private String entranceCode;
    @Schema(description = "答题入口来源 父：117241388026158888999898", requiredMode = Schema.RequiredMode.REQUIRED)
    private String entranceSource;
}
