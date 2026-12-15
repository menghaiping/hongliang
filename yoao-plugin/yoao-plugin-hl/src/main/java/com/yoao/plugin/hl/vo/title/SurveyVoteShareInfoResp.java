package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/6/25 11:10
 */
@Schema(description = "问卷分享信息返回参数")
@Data
public class SurveyVoteShareInfoResp implements Serializable {
    private static final long serialVersionUID = 4455356212433296719L;
    @Schema(description = "海报配图")
    private String posterUrl;
    @Schema(description = "问卷名称")
    private String voteName;
}
