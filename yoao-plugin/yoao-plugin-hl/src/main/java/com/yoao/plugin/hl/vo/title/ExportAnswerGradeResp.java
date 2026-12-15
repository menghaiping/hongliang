package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-30 10:21
 **/
@Schema(description = "下载答卷成绩")
@Data
public class ExportAnswerGradeResp implements Serializable {
    private static final long serialVersionUID = -9065478393499379241L;
    @Schema(description = "用户id")
    @ExcelProperty("用户id")
    private Long customerUserId;

    @Schema(description = "姓名")
    @ExcelProperty("姓名")
    private String customerName;

    @Schema(description = "手机号")
    @ExcelProperty("手机号")
    private String mobile;

    @Schema(description = "提交答卷时间")
    @ExcelProperty("提交答卷时间")
    private String submitTime;

    @Schema(description = "所用时间")
    @ExcelProperty("所用时间")
    private String useTime;

    @Schema(description = "分享人名称")
    @ExcelProperty("分享人")
    private String shareCustomerName;

    @Schema(description = "题目数量")
    @ExcelProperty("题目数量")
    private Integer titleCount;

    @Schema(description = "总分")
    @ExcelProperty("总分")
    private Double totalScore;

    @Schema(description = "实际得分")
    @ExcelProperty("实际得分")
    private Double score;

}
