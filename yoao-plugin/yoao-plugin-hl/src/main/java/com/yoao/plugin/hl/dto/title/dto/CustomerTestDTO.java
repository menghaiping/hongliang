package com.yoao.plugin.hl.dto.title.dto;

 
import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/7/3 13:50
 */
@Schema(description = "客户考试返回参数")
@Data
public class CustomerTestDTO implements Serializable {
    private static final long serialVersionUID = 6787508938312123220L;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "提交数量")
    private Integer submitNum;
    @Schema(description = "关联名称")
    private String relevanceName;
    @Schema(description = "试卷名称")
    private String paperName;
    @Schema(description = "试卷版本")
    private String paperVersionsCode;
    @Schema(description = "试卷或问卷 1试卷、2问卷")
    private Integer paperOrVoteType;
    @Schema(description = "答题入口来源")
    private String entranceSource;
    @Schema(description = "答题入口编码")
    private String entranceCode;
}
