package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-22 13:31
 **/
@Schema(description = "测试记录返回参数")
@Data
public class TestRecordResp implements Serializable {
    private static final long serialVersionUID = 2284595098953447743L;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷名称")
    private String paperName;
    @Schema(description = "题目数")
    private Integer titleNum;
    @Schema(description = "得分")
    private String score;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "试卷版本号")
    private String paperVersionsCode;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "关联类型")
    private String relevanceType;
    @Schema(description = "关联名称")
    private String relevanceName;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "答题入口来源  字典值")
    private String entranceSource;
    @Schema(description = "答题入口来源")
    private String entranceSourceName;

    @Schema(description = "题目类型int：1试卷，2问卷，3调研问卷")
    private Integer paperType;
}
