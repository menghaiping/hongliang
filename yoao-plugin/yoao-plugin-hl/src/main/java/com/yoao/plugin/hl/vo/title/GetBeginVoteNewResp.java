package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @ClassName GetBeginVoteNewResp
 * @Author CYS
 * @Date 2025/12/11 13:04
 * @Description
 **/
@Schema(description = "开始投票前获取最新版本信息返回参数")
@Data
public class GetBeginVoteNewResp implements Serializable {
    private static final long serialVersionUID = 3335198217546556198L;

    @Schema(description = "问卷版本编码--最新的")
    private String voteVersionsCode;

    @Schema(description = "是否已答")
    private String isAnswered;

    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;

    public GetBeginVoteNewResp(){

    }
    public GetBeginVoteNewResp(String voteVersionsCode) {
        this.voteVersionsCode = voteVersionsCode;
    }
}
