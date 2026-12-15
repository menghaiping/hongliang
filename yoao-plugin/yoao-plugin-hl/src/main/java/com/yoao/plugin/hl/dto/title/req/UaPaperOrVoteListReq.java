package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 移动端-试卷/调研问卷列表请求参数
 */
@Schema(description = "移动端-试卷/调研问卷列表请求参数")
@Data
public class UaPaperOrVoteListReq extends PageRequest {
    private static final long serialVersionUID = 1L;

    @Schema(description = "小程序类目 父：17915474775940001857890",required = true)
    private String miniCategory;

    @Schema(description = "归属分组 父：117811386638208888622115")
    private String belongGroup;

    @Schema(description = "试卷、调研问卷名称")
    private String paperOrSurveyVoteName;
}
