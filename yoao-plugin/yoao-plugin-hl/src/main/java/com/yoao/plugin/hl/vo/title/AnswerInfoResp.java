package com.yoao.plugin.hl.vo.title;
import com.yoao.plugin.hl.dto.title.req.SubmitCustomerInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-27 11:01
 **/
@Schema(description = "作答信息返回参数")
@Data
public class AnswerInfoResp implements Serializable {
    private static final long serialVersionUID = -6338570696685788057L;
    @Schema(description = "得分")
    private Integer score;
    @Schema(description = "是否正确")
    private String isTrue;
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目编码")
    private String titleVersionsCode;
    @Schema(description = "答案排序")
    private List<FillAnswerInfo> fillAnswerInfos;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "客户答案")
    private List<SubmitCustomerInfo> submitCustomerInfos;
}
