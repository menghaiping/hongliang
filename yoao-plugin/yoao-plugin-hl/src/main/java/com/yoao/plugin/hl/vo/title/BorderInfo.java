package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/22 9:41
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
 * @create: 2025-04-22 09:41
 **/
@Schema(description = "边框信息 返回参数")
@Data
public class BorderInfo {
    @Schema(description = "边框位置")
    private String borderSite;
    @Schema(description = "边框颜色")
    private String borderColor;
    @Schema(description = "边框格式")
    private String borderStyle;
}
