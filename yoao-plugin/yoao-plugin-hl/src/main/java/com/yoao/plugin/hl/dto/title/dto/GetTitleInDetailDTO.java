package com.yoao.plugin.hl.dto.title.dto;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-22 15:15
 **/
@Schema(description = "答卷详情返回参数")
@Data
public class GetTitleInDetailDTO extends BaseRequest {
    private static final long serialVersionUID = 7234859072750668042L;
    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "题型")
    private String titleType;

    @Schema(description = "题干名称")
    private String titleStemName;

    @Schema(description = "分值")
    private Integer score;

    @Schema(description = "解析")
    private String analysis;

    @Schema(description = "客户答案编码")
    private String paperCustomerCode;

    @Schema(description = "是否正确")
    private String isTrue;

    @Schema(description = "核心关键词")
    private String kernelKeyword;

    @Schema(description = "版本号")
    private String titleVersionsCode;

    @Schema(description = "试卷编码")
    private String paperCode;

    @Schema(description = "试卷版本号")
    private String paperVersionsCode;

}
