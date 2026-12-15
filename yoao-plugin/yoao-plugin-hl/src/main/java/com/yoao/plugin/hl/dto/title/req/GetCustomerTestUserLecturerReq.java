package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/3/10 16:41
 */

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-03-10 16:41
 **/
@Schema(description = "获取客户作业--讲师 请求参数")
@Data
public class GetCustomerTestUserLecturerReq extends PageRequest {
    private static final long serialVersionUID = -398886828288029146L;
    @Schema(description = "课程 code")
    private String courseCode;
    @Schema(description = "课期 code")
    private String lessonCode;
}
