package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/26 17:59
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
 * @create: 2024-12-26 17:59
 **/
@Schema(description = "学员作业点评列表 返回参数")
@Data
public class CustomerTestRecommendListResp implements Serializable {
    private static final long serialVersionUID = 2044774047797684422L;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "客户姓名")
    private String customerName;
    @Schema(description = "客户头像")
    private String headImg;
    @Schema(description = "组号")
    private String groupNumber;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "点评人员编码")
    private String commentCustomerCode;
    @Schema(description = "点评人员名称")
    private String commentCustomerName;
    @Schema(description = "点评人员班长团最高身份")
    private String monitorGroupHighestIdentity;
    @Schema(description = "点评人员班长团最高身份名称")
    private String monitorGroupHighestIdentityName;
    @Schema(description = "是否本人点评")
    private String isOwnComment;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "是否优秀")
    private String isExcellent;

}
