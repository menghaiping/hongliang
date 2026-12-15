package com.yoao.plugin.hl.dto.title.req;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/6/11 20:39
 */
@Schema(description = "提交子标题请求参数")
@Data
public class SubmitSurveyVoteSubTitleReq {
    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "题目版本号")
    private String titleVersionsCode;

    @Schema(description = "是否使用了AI")
    @TableField(value = "is_user_ai")
    private String isUserAi;

    @Schema(description = "附件")
    private List<MaterialInfo> materialInfo;

    @Schema(description = "提交内容")
    private List<SubmitSurveyVoteItemReq> submitSurveyVoteItemReqList;
}
