package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-02 18:00
 **/
@Schema(description = "问题跟踪列表返回参数")
@Data
public class QuestionTrackingPageResp implements Serializable {
    private static final long serialVersionUID = -6114183083987021516L;
    @Schema(description = "问题跟踪编码")
    private String questionTrackingCode;
    @Schema(description = "问题数量")
    private Integer questionNum;
    @Schema(description = "解决数量")
    private Integer solveQuestionNum;
    @Schema(description = "姓名")
    private String name;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "客户归属")
    private String belongCustomer;
    @Schema(description = "分享人")
    private String shareName;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "提交时间")
    private LocalDateTime submitTime;
    @Schema(description = "修改时间")
    private LocalDateTime gmtModified;
    //@Schema(description = "各种归属列表")
    //private List<GetCustomerAndPartnerBelongDetailResp> belongList;
    @Schema(description = "关联课期")
    private String relevanceOfflineLessonName;
    @Schema(description = "关联直播")
    private String relevanceLiveSceneName;
    @Schema(description = "完善信息")
    private String remark;
}
