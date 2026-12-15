package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/8/1 15:09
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
 * @create: 2025-08-01 15:09
 **/
@Schema(description = "交换信息")
@Data
public class TitleExchangeInfo {
    @Schema(description = "交换编码--题干")
    private String exchangeCodeTitle;
    @Schema(description = "交换体--题干")
    private String exchangeContentTitle;
    @Schema(description = "交换编码--答案")
    private String exchangeCodeAnswer;
    @Schema(description = "交换体--答案")
    private String exchangeContentAnswer;
}
