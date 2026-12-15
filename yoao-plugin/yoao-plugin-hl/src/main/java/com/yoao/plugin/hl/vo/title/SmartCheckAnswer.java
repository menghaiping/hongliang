package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/8/11 15:40
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-08-11 15:40
 **/
@Schema(description = "只能校验客户答案")
@Data
public class SmartCheckAnswer implements Serializable {
    @Schema(description = "版本编码")
    private String titleVersionsCode;
    @Schema(description = "综合相似度")
    private Double overallSimilarity;
    @Schema(description = "语义相似度")
    private Double semanticSimilarity;
    @Schema(description = "情感相似度")
    private Double sentimentSimilarity;
    @Schema(description = "句子1")
    private String sentence1;
    @Schema(description = "句子2")
    private String sentence2;
    @Schema(description = "排序")
    private Integer answerSort;
}
