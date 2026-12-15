package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/2 9:21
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
 * @create: 2024-12-02 09:21
 **/
@Schema(description = "根据入口编码查问题跟踪 返回参数")
@Data
public class QuestionTrackingDtl {
    @Schema(description = "问题")
    private String questionName;
    @Schema(description = "排序")
    private Integer sort;
}
