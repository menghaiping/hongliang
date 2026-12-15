package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/8/2 14:27
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-08-02 14:27
 **/

@Data
public class ChoiceTitleReq {
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "交换编码")
    private String exchangeCode;
}
