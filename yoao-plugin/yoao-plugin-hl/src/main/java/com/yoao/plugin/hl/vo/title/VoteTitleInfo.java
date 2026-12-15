package com.yoao.plugin.hl.vo.title;

import com.yoao.plugin.hl.dto.title.req.TitleStemAndAnalysisInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-13 15:27
 **/
@Schema(description = "问卷问题统计返回参数")
@Data
public class VoteTitleInfo {
    @Schema(description = "题型")
    private String titleType;

    @Schema(description = "题干")
    private TitleStemAndAnalysisInfo titleStemInfo;

    @Schema(description = "选项")
    private List<VoteOptionStatisticInfo> options;

    @Schema(description = "可选数量")
    private Integer voteOptionNum;

    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "题目版本")
    private String titleVersionsCode;

    @Schema(description = "投过此投票提的人数")
    private Integer answerNum;

}
