package com.yoao.plugin.hl.dto.title.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-03 08:44
 **/
@Schema(description = "问题跟踪列表返回参数")
@Data
public class QuestionTrackingPageDTO implements Serializable {
    private static final long serialVersionUID = 3352388560313146509L;
    @Schema(description = "问题跟踪编码")
    private String questionTrackingCode;
    @Schema(description = "问题数量")
    private Integer questionNum;
    @Schema(description = "解决数量")
    private Integer solveQuestionNum;
    @Schema(description = "客户code")
    private String customerCode;
    @Schema(description = "分享人code")
    private String shareCustomerCode;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "提交时间")
    private LocalDateTime submitTime;
    @Schema(description = "修改时间")
    private LocalDateTime gmtModified;
    @Schema(description = "完善信息")
    private String remark;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "关联入口")
    private String entranceSource;
}
