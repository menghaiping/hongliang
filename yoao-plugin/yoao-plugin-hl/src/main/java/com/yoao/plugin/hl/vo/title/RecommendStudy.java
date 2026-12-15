package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/2/12 15:45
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
 * @create: 2025-02-12 15:45
 **/
@Schema(description = "推荐学习")
@Data
public class RecommendStudy {
    @Schema(description = "推荐学习编码")
    private String code;
    @Schema(description = "推荐学习图片")
    private String img;
    @Schema(description = "版本编码")
    private String versionsCode;

}
