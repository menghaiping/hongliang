package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-29 17:35
 **/
@Schema(description = "查看问卷问题详情返回参数")
@Data
public class CheckVoteQuestionDataResp implements Serializable {
    private static final long serialVersionUID = -2788928985791849213L;
    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "答案")
    private String answer;
    @Schema(description = "流程图的字")
    private String flowText;
    @Schema(description = "流程图的图")
    private String flowImg;
    @Schema(description = "导入客户答案")
    private String customerExcelUrl;
    @Schema(description = "客户答案图片")
    private List<String> customerAnswerImgList;
//    @Schema(description = "附件")
//    private String annexUrl;
}
