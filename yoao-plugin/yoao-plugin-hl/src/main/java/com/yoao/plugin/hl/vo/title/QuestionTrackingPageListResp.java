package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/8/28 17:15
 */

import com.alibaba.excel.annotation.format.DateTimeFormat;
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
 * @create: 2024-08-28 17:15
 **/
@Schema(description = "学员问题跟踪列返回参数")
@Data
public class QuestionTrackingPageListResp implements Serializable {
    private static final long serialVersionUID = -1044221035367944909L;
    @Schema(description = "问题跟踪编码")
    private String questionTrackingCode;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "关联产品编码")
    private String relevanceProductCode;
    @Schema(description = "关联类型")
    private String relevanceType;
    @Schema(description = "关联名称")
    private String relevanceName;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "状态 字典值")
    private String status;
    @Schema(description = "状态")
    private String statusName;
    @Schema(description = "进度")
    private String schedule;
}
