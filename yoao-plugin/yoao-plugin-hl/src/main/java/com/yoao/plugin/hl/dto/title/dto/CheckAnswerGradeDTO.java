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
 * @create: 2023-12-22 10:57
 **/
@Schema(description = "查看答题成绩返回参数")
@Data
public class CheckAnswerGradeDTO extends BaseRequest {
    private static final long serialVersionUID = -1709418996211299689L;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "分数")
    private Integer score;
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
    @Schema(description = "所用时间")
    private Long useTime;
    @Schema(description = "题目模版")
    private String titleTemplateUrl;
    @Schema(description = "题目模版名称")
    private String titleTemplateName;
    @Schema(description = "选题方式")
    private String chooseTitleType;
    @Schema(description = "题目数量")
    private Integer titleCount;
    @Schema(description = "总分值")
    private Integer totalScore;
    @Schema(description = "分享人编码")
    private String shareCustomerCode;
    @Schema(description = "分享人id")
    private Long shareCustomerUserId;
}
