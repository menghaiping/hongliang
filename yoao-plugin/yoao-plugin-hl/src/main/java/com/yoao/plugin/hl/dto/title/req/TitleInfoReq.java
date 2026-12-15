package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/8/2 9:37
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-08-02 09:37
 **/
@Schema(description = "获取题目信息请求参数")
@Data
@NoArgsConstructor
public class TitleInfoReq {
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "交换编码,填空题的不固定试题不用传")
    private String exchangeCode;

    public TitleInfoReq(String titleVersionsCode) {
        this.titleVersionsCode = titleVersionsCode;
    }

    public TitleInfoReq(String titleVersionsCode, String exchangeCode) {
        this.titleVersionsCode = titleVersionsCode;
        this.exchangeCode = exchangeCode;
    }
}
