package com.yoao.plugin.hl.vo.title;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @author tdd
 * @data 2026/6/23 10:54
 */
@Schema(description = "获取调研问卷海报配图返回参数")
@Data
public class GetSurveyVotePosterUrlResp implements Serializable {
    private static final long serialVersionUID = 8009815348665658515L;
    @Schema(description = "海报配图")
    private String posterUrl;
}
