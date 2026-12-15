package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/11 15:50
 */

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-11-11 15:50
 **/
@Schema(description = "学员课程作业返回参数")
@Data
public class CustomerTestResp implements Serializable {
    private static final long serialVersionUID = -1162068845950810503L;
    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "最高等级身份名称")
    private String businessIdentityName;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "客户头像")
    private String headImg;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "提交数量")
    private Integer submitNum;
    @Schema(description = "关联名称")
    private String relevanceName;
    @Schema(description = "提交信息")
    private List<CustomerSubmitInfo> customerSubmitInfos;
    @Schema(description = "试卷名称")
    private String paperName;
    @Schema(description = "试卷或问卷 1试卷、2问卷")
    private Integer paperOrVoteType;
}
