package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/11/10 19:40
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-11-10 19:40
 **/
@Schema(description = "获取客户问卷信息返回参数")
@Data
public class GetCustomerVoteInfoResp implements Serializable {
    @Schema(description = "问卷编码")
    private String voteCode;
    @Schema(description = "问卷版本")
    private String voteVersionsCode;
    @Schema(description = "客户问题")
    private List<CustomerQuestionResp> customerQuestionRespList;
}
