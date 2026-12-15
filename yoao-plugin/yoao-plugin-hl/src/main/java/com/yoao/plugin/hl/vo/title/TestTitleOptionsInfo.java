package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/17 14:48
 */

import com.yoao.plugin.hl.dto.title.req.MaterialInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-10-17 14:48
 **/
@Schema(description = "课中作业题目统计（试卷、问卷） 请求参数")
@Data
public class TestTitleOptionsInfo {
    @Schema(description = "名称")
    private String Name;

    @Schema(description = "素材")
    private List<MaterialInfo> materials;

    @Schema(description = "选项排序")
    private Integer optionSort;

    @Schema(description = "选项code")
    private String optionCode;

    @Schema(description = "是否是答案")
    private String isAnswer;

    @Schema(description = "回答人数")
    private Integer answerNum;

    @Schema(description = "回答人数占比")
    private Integer proportion;
}
