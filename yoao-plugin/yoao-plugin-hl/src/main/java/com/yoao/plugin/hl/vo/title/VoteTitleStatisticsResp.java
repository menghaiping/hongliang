package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-01 09:19
 **/
@Schema(description = "问卷问题统计返回参数")
@Data
public class VoteTitleStatisticsResp implements Serializable {
    private static final long serialVersionUID = 268385872753053250L;
    @Schema(description = "问卷名称")
    private String voteName;
    @Schema(description = "问卷编码")
    private String voteCode;
    @Schema(description = "问卷题目信息")
    private List<VoteTitleInfo> voteTitleInfos;
}
