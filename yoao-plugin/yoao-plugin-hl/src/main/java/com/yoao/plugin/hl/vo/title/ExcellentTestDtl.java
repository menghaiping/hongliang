package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/24 13:11
 */

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-04-24 13:11
 **/
@Data
public class ExcellentTestDtl {
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "类型--字典值")
    private String type;
    @Schema(description = "类型")
    private String typeName;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "是否是优秀作业")
    private String isExcellent;
    @Schema(description = "班长团最高身份名称")
    private String monitorGroupHighestIdentityName;
}
