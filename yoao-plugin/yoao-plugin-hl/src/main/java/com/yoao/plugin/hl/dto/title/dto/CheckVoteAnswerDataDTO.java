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
 * @create: 2024-03-22 17:54
 **/
@Schema(description = "查看问卷答卷数据返回参数")
@Data
public class CheckVoteAnswerDataDTO implements Serializable {
    private static final long serialVersionUID = -1404429751509131429L;
    @Schema(description = "客户作答code")
    private String paperCustomerCode;
    @Schema(description = "用户id")
    private Long customerUserId;
    @Schema(description = "客户code")
    private String customerCode;
    @Schema(description = "姓名")
    private String customerName;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "提交答卷时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "开始的答卷时间")
    @DateTimeFormat
    private LocalDateTime beginAnswerTime;
    @Schema(description = "所用时间")
    private Long useTime;
    @Schema(description = "来源")
    private String source;
    @Schema(description = "试卷版本编码")
    private String paperVersionsCode;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "答题入口来源")
    private String entranceSource;
    @Schema(description = "分享人编码")
    private String shareCustomerCode;
    @Schema(description = "分享人id")
    private Long shareCustomerUserId;

}
