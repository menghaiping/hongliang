package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/11 16:25
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-10-11 16:25
 **/
@Schema(description = "校验是否已答返回参数")
@Data
public class CheckIsAnswerResp implements Serializable {
    private static final long serialVersionUID = 5274792379705431301L;

    @Schema(description = "是否已答")
    private String isAnswered;

    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;

    @Schema(description = "是否收集中")
    private String isCollecting;

}
