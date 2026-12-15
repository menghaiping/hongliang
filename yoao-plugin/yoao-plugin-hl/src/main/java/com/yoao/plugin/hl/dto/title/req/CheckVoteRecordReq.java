package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/15 11:05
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
 * @create: 2024-10-15 11:05
 **/
@Schema(description = "查看投票纪录 请求参数")
@Data
public class CheckVoteRecordReq extends BaseRequest {
    private static final long serialVersionUID = -8245242736904585052L;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
}
