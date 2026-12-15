package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/3/11 17:21
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-03-11 17:21
 **/
@Schema(description = "查看问题详情--讲师 返回参数")
@Data
public class CheckQuestionTrackingDetailUerLecturerDTO {
    @Schema(description = "状态")
    private String status;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "问题跟踪编码")
    private String questionTrackingCode;
    @Schema(description = "子问题信息")
    private List<SubQuestionTrackingInfoDTO> subQuestionTrackingInfoDTOList;
}
