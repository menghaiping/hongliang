package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/3/10 16:47
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-03-10 16:47
 **/
@Schema(description = "获取客户作业--讲师 返回参数")
@Data
public class GetCustomerTestUserLecturerDTO implements Serializable {
    private static final long serialVersionUID = 4344562156220578401L;
    @Schema(description = "作业名称")
    private String name;
    @Schema(description = "作业编码")
    private String code;
    @Schema(description = "版本编码")
    private String versionsCode;
    @Schema(description = "归属模块--字典值")
    private String belongModule;
    @Schema(description = "归属模块")
    private String belongModuleName;

}
