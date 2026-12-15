package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/13 11:13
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
 * @create: 2024-11-13 11:13
 **/
@Schema(description = "查看客户已答试卷、问卷 返回参数")
@Data
public class CheckCustomerAnsweredDTO implements Serializable {
    private static final long serialVersionUID = -2596840142486197186L;
    @Schema(description = "试卷、问卷编码")
    private String paperOrVoteCode;
    @Schema(description = "试卷、问卷名称")
    private String paperName;
    @Schema(description = "提交试卷")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "分值")
    private Integer score;
    @Schema(description = "1试卷、2问卷")
    private String paperOrVoteType;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "版本编码")
    private String versionsCode;
    @Schema(description = "是否立即显示成绩")
    private String isAnswerShowScore;
    @Schema(description = "是否是优秀作业")
    private String isExcellent;
    @Schema(description = "点评人员编码")
    private String commentCustomerCode;
    @Schema(description = "评论人身份名称")
    private String commentIdentityName;

}
