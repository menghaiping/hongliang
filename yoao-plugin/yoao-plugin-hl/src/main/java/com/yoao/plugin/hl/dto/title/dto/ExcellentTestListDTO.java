package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/24 13:30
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
 * @create: 2025-04-24 13:30
 **/
@Schema(description = "优秀作业列表返回参数")
@Data
public class ExcellentTestListDTO implements Serializable {
    private static final long serialVersionUID = -3554039295926558562L;
    @Schema(description = "作业名称")
    private String name;
    @Schema(description = "作业编码")
    private String code;
    @Schema(description = "版本编码")
    private String versionsCode;
    @Schema(description = "归属模块")
    private String belongModule;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "评论人编码")
    private String commentCustomerCode;
    @Schema(description = "是否优秀")
    private String isExcellent;
    @Schema(description = "评论人身份名称")
    private String commentIdentityName;

}
