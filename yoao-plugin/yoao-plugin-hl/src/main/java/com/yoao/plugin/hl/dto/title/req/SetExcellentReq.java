package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/24 10:56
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
 * @create: 2025-04-24 10:56
 **/
@Schema(description = "设置优秀作业 请求参数")
@Data
public class SetExcellentReq extends BaseRequest {
    private static final long serialVersionUID = -6076004885178939856L;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "是否优秀,父：1596682955895228010358")
    private String isExcellent;
}
