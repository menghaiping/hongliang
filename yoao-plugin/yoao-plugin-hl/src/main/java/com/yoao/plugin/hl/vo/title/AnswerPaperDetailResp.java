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
 * @create: 2023-12-22 14:01
 **/
@Schema(description = "答卷详情返回参数")
@Data
public class AnswerPaperDetailResp implements Serializable {
    private static final long serialVersionUID = -1901997067115849144L;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "姓名")
    private String customerName;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "提交答卷时间")
    private LocalDateTime submitTime;
    @Schema(description = "所用时间")
    private String useTime;
    @Schema(description = "题目数量")
    private Integer titleNum;
    @Schema(description = "总分值")
    private Integer score;
    @Schema(description = "正确率")
    private Integer accuracy;
    @Schema(description = "客户分数")
    private Integer customerScore;
    @Schema(description = "是否立即显示成绩")
    private String isAnswerShowScore;
    @Schema(description = "试卷题目信息")
    private List<TitleInDetail> titleInDetailList;
    @Schema(description = "点评人编码")
    private String commentCustomerCode;
    @Schema(description = "点评人名称")
    private String commentCustomerName;
    @Schema(description = "点评人员班长团最高身份")
    private String monitorGroupHighestIdentity;
    @Schema(description = "点评人员班长团最高身份名称")
    private String monitorGroupHighestIdentityName;
    @Schema(description = "入口编码")
    private String entranceCode;
    @Schema(description = "点评时间")
    @DateTimeFormat
    private LocalDateTime commentTime;
    @Schema(description = "归属分组")
    private String belongGroup;
    @Schema(description = "考试类型")
    private String testType;
    @Schema(description = "选题方式")
    private String chooseTitleType;
    @Schema(description = "选题数量")
    private Integer chooseTitleNum;
}
