package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/3/10 16:25
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-03-10 16:25
 **/
@Schema(description = "获取客户作业--讲师 返回参数")
@Data
public class GetCustomerTestUserLecturerResp implements Serializable {
    private static final long serialVersionUID = -229270713440478184L;
    @Schema(description = "提交客户数")
    private Integer submitCustomerNum = 0;
    @Schema(description = "提交作业数")
    private Integer submitTestNum = 0;
    @Schema(description = "客户作业信息")
    private List<CustomerCourseTestInfo> customerCourseTestInfoList;
}
