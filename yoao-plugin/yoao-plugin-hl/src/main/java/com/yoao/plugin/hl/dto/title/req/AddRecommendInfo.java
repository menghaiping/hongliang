package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/26 13:49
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
 * @create: 2024-12-26 13:49
 **/
@Schema(description = "推荐信息")
@Data
public class AddRecommendInfo {
    @Schema(description = "推荐编码")
    private String recommendCode;
    @Schema(description = "推荐子类型")
    private String recommendSubType;
    @Schema(description = "推荐名称")
    private String recommendName;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "主图")
    private String imgMain;
}
