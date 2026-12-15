package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-29 17:29
 **/
@Schema(description = "查看问卷问题详情")
@Data
public class CheckVoteQuestionDataReq extends PageRequest {
    private static final long serialVersionUID = -48112483882468624L;
    @Schema(description = "问卷编码")
    private String voteCode;
    @Schema(description = "问卷版本编码")
    private String voteVersionsCode;
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "答案")
    private String answer;
    @Schema(description = "答案排序")
    private Integer answerSort;
    @Schema(description = "问卷：vote 、试卷：paper")
    private String paperOrVote;
}
