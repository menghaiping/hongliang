package com.yoao.plugin.hl.dto.title.dto;

 
import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-30 10:31
 **/
@Schema(description = "下载答卷数据")
@Data
public class ExportAnswerGradeDTO implements Serializable {
    private static final long serialVersionUID = 3463858857226109325L;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "分数")
    private Double score;
    @Schema(description = "提交答卷时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "来源")
    private String source;
    @Schema(description = "开始答题时间")
    @DateTimeFormat
    private LocalDateTime beginAnswerTime;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷版本")
    private String paperVersionsCode;
    @Schema(description = "关联入口")
    private String entranceSource;
    @Schema(description = "关联入口编码")
    private String entranceCode;
    @Schema(description = "答题用时")
    private Long useTime;
    @Schema(description = "题目数量")
    private Integer titleCount;
    @Schema(description = "总分值")
    private Double totalScore;
    @Schema(description = "分享人编码")
    private String shareCustomerCode;
}
