package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-07 08:50
 **/
@Schema(description = "移动端问题详情返回参数")
@Data
public class UaQuestionInfo {
    @Schema(description = "问题名称")
    private String questionName;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "标记时间")
    @DateTimeFormat
    private LocalDateTime flagTime;
    @Schema(description = "问题追踪详情编码")
    private String questionTrackingDtlCode;
}
