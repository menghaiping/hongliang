package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/25 18:01
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-04-25 18:01
 **/
@Schema(description = "题目信息")
@Data
public class CustomerTitleInfo {
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "题目排序")
    private Integer sort;
    @Schema(description = "客户答案")
    private String customerAnswer;
    @Schema(description = "客户答案图片")
    private List<String> customerAnswerImgList;
}
