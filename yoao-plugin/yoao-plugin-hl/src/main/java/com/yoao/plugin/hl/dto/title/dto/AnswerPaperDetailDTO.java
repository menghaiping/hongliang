package com.yoao.plugin.hl.dto.title.dto;

import com.yoao.boot.common.BaseRequest;
 
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-22 14:54
 **/
@Schema(description = "答卷详情返回参数")
@Data
public class AnswerPaperDetailDTO extends BaseRequest {
    private static final long serialVersionUID = -3849409041976327332L;
    @Schema(description = "提交答卷时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "总分值")
    private Integer score;
    @Schema(description = "客户分数")
    private Integer customerScore = 0;
    @Schema(description = "开始答题时间")
    @DateTimeFormat
    private LocalDateTime beginAnswerTime;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷版本编码")
    private String paperVersionsCode;
    @Schema(description = "题目分值")
    private Integer titleScore;
    @Schema(description = "答卷用时")
    private Long useTime;
    @Schema(description = "是否立即显示成绩")
    private String isAnswerShowScore;
    @Schema(description = "入口编码")
    private String entranceCode;
    @Schema(description = "点评人编码")
    private String commentCustomerCode;
    @Schema(description = "点评")
    private String comment;
    @Schema(description = "点评时间")
    private LocalDateTime commentTime;
    @Schema(description = "评论人身份名称")
    private String commentIdentityName;
    @Schema(description = "交换体编码")
    private String exchangeCode;
    @Schema(description = "选题方式")
    private String chooseTitleType;
}
