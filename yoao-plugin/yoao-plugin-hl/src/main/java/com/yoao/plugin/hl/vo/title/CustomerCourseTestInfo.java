package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/3/10 16:34
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-03-10 16:34
 **/
@Schema(description = "客户作业信息")
@Data
public class CustomerCourseTestInfo {
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "提交数量")
    private Integer submitNum;
    @Schema(description = "作业信息")
    private List<CourseTestInfo> courseTestInfoList;
}
