package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/20 15:06
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-09-20 15:06
 **/
@Schema(description = "问题跟踪列表导出(问题维度)返回参数")
@Data
public class ExportQuestionTrackingQuestionDimensionalityListDTO implements Serializable {
    private static final long serialVersionUID = -4740497246773952792L;
    @Schema(description = "子问题编码: 问题跟踪编码 + 子问题排序")
    private String subQuestionCode;
    @Schema(description = "子问题")
    private String questionName;
    @Schema(description = "子问题状态")
    private String status;
    @Schema(description = "标记时间")
    private LocalDateTime flagTime;
    @Schema(description = "标记人code")
    private String flagCustomerCode;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "问题跟踪编码")
    private String questionTrackingCode;
}
