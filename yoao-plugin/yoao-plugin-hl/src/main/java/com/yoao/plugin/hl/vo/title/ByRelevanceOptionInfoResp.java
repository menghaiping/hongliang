package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/24 17:40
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
 * @create: 2025-04-24 17:40
 **/
@Schema(description = "被关联的选项信息")
@Data
public class ByRelevanceOptionInfoResp {
    @Schema(description = "选项编码")
    private String optionCode;
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "版本号")
    private String titleVersionsCode;
    @Schema(description = "被关联的题目编码")
    private String relevanceTitleCode;
}
