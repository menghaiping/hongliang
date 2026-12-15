package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/25 10:01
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
 * @create: 2024-12-25 10:01
 **/
@Schema(description = "推荐学习信息")
@Data
public class RecommendStudyInfo {
    @Schema(description = "推荐编码")
    private String recommendCode;
    @Schema(description = "推荐子类型")
    private String recommendSubType;
    @Schema(description = "推荐名称")
    private String recommendName;
}
