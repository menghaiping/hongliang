package com.yoao.plugin.hl.dto.title.dto;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-26 16:32
 **/
@Schema(description = "获取试卷试题列表-分页返回参数")
@Data
public class GetPaperTitlePageDTO extends BaseRequest {
    private static final long serialVersionUID = -6696989960415307580L;
    @Schema(description = "题型")
    private String titleType;

    @Schema(description = "题干名称")
    private String titleStemName;

    @Schema(description = "分值")
    private Integer score;

    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "题目版本")
    private String titleVersionsCode;
}
