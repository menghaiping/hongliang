package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/25 16:30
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
 * @create: 2024-09-25 16:30
 **/
@Schema(description = "线下课程关联信息")
@Data
public class offlineRelevanceInfo{
    private static final long serialVersionUID = 1860644872359979258L;
    @Schema(description = "关联编码 唯一编码 如：版本号")
    private String relevanceCode;
    @Schema(description = "归属模块 父：117260403689038888565930")
    private String belongModule;
    @Schema(description = "排序")
    private Integer sort;
}
