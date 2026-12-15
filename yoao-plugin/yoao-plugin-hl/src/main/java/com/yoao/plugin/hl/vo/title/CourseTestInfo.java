package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/3/10 16:30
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
 * @create: 2025-03-10 16:30
 **/
@Schema(description = "作业信息")
@Data
public class CourseTestInfo {
    @Schema(description = "类型--字典值")
    private String type;
    @Schema(description = "类型")
    private String typeName;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "是否点评")
    private String isComment;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
}
