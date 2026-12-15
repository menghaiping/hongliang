package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/11/27 9:32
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
 * @create: 2025-11-27 09:32
 **/
@Schema(description = "获取登录人未答作业列表返回参数")
@Data
public class GetCustomerNoDoTestPageDTO implements Serializable {
    private static final long serialVersionUID = -5875866192152006010L;
    @Schema(description = "课期编码")
    private String lessonCode;
    @Schema(description = "作业数")
    private Integer testNum;
}
