package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/8/29 14:53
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
 * @create: 2024-08-29 14:53
 **/
@Schema(description = "题库关联课程/直播信息返回参数")
@Data
public class RelevanceInfo {
    @Schema(description = "关联编码")
    private String relevanceCode;
    @Schema(description = "关联产品编码")
    private String relevanceProductCode;
    @Schema(description = "关联类型")
    private String relevanceType;
    @Schema(description = "关联名称")
    private String relevanceName;
    @Schema(description = "线上课程类型")
    private String studyType;
}
