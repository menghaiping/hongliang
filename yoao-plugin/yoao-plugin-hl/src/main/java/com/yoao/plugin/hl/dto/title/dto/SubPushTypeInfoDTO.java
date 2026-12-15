package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/8 9:14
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
 * @create: 2025-04-08 09:14
 **/
@Schema(description = "推荐子类型信息")
@Data
public class SubPushTypeInfoDTO {
    @Schema(description = "子类型--字典值")
    private String subType;
    @Schema(description = "子类型")
    private String subTypeName;
}
