package com.yoao.plugin.hl.dto.title.dto;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.yoao.boot.common.BaseRequest;
 
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-22 13:38
 **/
@Schema(description = "测试记录返回参数")
@Data
public class TestRecordDTO extends BaseRequest {
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷名称")
    private String paperName;
    @Schema(description = "题目数")
    private Integer titleNum;
    @Schema(description = "得分")
    private Integer score;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "试卷版本号")
    private String paperVersionsCode;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "答题入口来源  字典值")
    private String entranceSource;
}
