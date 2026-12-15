package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-05-08 17:57
 **/
@Schema(description = "提交客户试卷请求参数")
@Data
public class SubmitCustomerInfo {
    @Schema(description = "名称")
    private String name;

    @Schema(description = "排序")
    private Integer answerSort;

    @Schema(description = "流程图的字")
    private String flowText;

    @Schema(description = "流程图的图")
    private String flowImg;

    @Schema(description = "导入客户答案")
    private String customerExcelUrl;

    @Schema(description = "客户答案图片")
    private List<String> customerAnswerImgList;

//    @Schema(description = "附件")
//    private String annexUrl;

}
