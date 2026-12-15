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
@Schema(description = "子问题信息")
@Data
public class SubQuestionTrackingInfoDTO {
    @Schema(description = "状态")
    private String status;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "子问题")
    private String questionName;
    @Schema(description = "问题跟踪编码")
    private String questionTrackingCode;

}
