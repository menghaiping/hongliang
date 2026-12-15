package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @ClassName GetBeginAnswerNewResp
 * @Author CYS
 * @Date 2025/12/11 8:31
 * @Description
 **/
@Schema(description = "开始答题前获取最新版本信息返回参数")
@Data
public class GetBeginAnswerNewResp implements Serializable {
    private static final long serialVersionUID = 2178504165210188849L;

    @Schema(description = "试卷版本编码--最新的")
    private String paperVersionsCode;

    @Schema(description = "是否已答")
    private String isAnswered;

    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;

    public GetBeginAnswerNewResp(){

    }
    public GetBeginAnswerNewResp(String paperVersionsCode) {
        this.paperVersionsCode = paperVersionsCode;
    }

}
