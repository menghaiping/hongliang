package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/20 11:17
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-09-20 11:17
 **/
@Schema(description = "新建问题跟踪请求参数")
@Data
public class RelevanceInfoReq {
    @Schema(description = "关联类型")
    private String relevanceType;
    @Schema(description = "关联code")
    private String relevanceProductCode;
}
