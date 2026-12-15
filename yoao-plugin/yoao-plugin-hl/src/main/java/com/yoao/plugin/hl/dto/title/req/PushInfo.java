package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/7 16:19
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-04-07 16:19
 **/
@Schema(description = "推送信息")
@Data
public class PushInfo {
    @Schema(description = "推送子类型--字典值")
    private String subType;
    @Schema(description = "推送子类型")
    private String subTypeName;
}
