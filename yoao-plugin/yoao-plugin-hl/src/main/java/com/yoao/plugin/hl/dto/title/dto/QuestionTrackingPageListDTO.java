package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/8/28 17:32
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
 * @create: 2024-08-28 17:32
 **/
@Schema(description = "学员问题跟踪列返回参数")
@Data
public class QuestionTrackingPageListDTO implements Serializable {
    private static final long serialVersionUID = -6056695296485637247L;
    @Schema(description = "问题跟踪编码")
    private String questionTrackingCode;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "关联入口")
    private String entranceSource;
    @Schema(description = "提交时间")
    private LocalDateTime submitTime;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "进度")
    private String schedule;
}
