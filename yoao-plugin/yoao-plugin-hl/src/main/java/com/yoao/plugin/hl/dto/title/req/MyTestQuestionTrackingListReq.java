package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/8/29 17:10
 */

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-08-29 17:10
 **/
@Schema(description = "我的测试（问题跟踪）请求参数")
@Data
public class MyTestQuestionTrackingListReq extends PageRequest {
    private static final long serialVersionUID = 893331546960966179L;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
}
