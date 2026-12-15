package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/11 10:06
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
 * @create: 2024-10-11 10:06
 **/
@Schema(description = "文档导入选项信息")
@Data
public class AddOptionsInfo {
    @Schema(description = "是否是正确答案")
    private String isAnswer;
    @Schema(description = "选项")
    private String option;
    @Schema(description = "排序")
    private Integer optionSort;

}
