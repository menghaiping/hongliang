package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/25 15:12
 */
@Schema(description = "客户问卷数据导出参数")
@Data
public class ExportCustomerVoteDataResp implements Serializable {
    private static final long serialVersionUID = 3912035821805816048L;
    @Schema(description = "用户ID")
    @ExcelProperty(value = "用户ID")
    private Long customerUserId;
    @Schema(description = "客户姓名")
    @ExcelProperty(value = "客户")
    private String customerName;
    @Schema(description = "手机号")
    @ExcelProperty(value = "手机号")
    private String mobile;
    @Schema(description = "答题数量")
    @ExcelProperty(value = "答题数量")
    private Integer answerNum;
    @Schema(description = "答题时长")
    @ExcelProperty(value = "答题时长")
    private String userTime;
    @Schema(description = "总计分")
    @ExcelProperty(value = "总计分")
    private Double totalScore;
    @Schema(description = "关联名称")
    @ExcelProperty(value = "关联入口")
    private String relevanceName;
    @Schema(description = "组号(桌号)")
    @ExcelProperty(value = "所属桌号")
    private String groupNo;
    @Schema(description = "系统终端名称")
    @ExcelProperty(value = "来源渠道")
    private String terminalName;
    @Schema(description = "共创客服经理名称")
    @ExcelProperty(value = "共创客服经理")
    private String customerManagerManName;
    @Schema(description = "分享人名称")
    @ExcelProperty(value = "分享人")
    private String shareCustomerName;
    @Schema(description = "提交时间")
    @ExcelProperty(value = "提交时间")
    private String submitTimeString;

}
