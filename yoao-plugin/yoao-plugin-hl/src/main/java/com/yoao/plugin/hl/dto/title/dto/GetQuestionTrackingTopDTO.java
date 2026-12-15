package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/3/11 17:42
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
 * @create: 2025-03-11 17:42
 **/
@Schema(description = "问题信息")
@Data
public class GetQuestionTrackingTopDTO {

    @Schema(description = "问题")
    private String questionName;

    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "问题跟踪编码")
    private String questionTrackingCode;

}
