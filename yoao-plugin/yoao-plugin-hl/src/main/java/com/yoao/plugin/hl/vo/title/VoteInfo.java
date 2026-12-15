package com.yoao.plugin.hl.vo.title;

import com.yoao.plugin.hl.dto.title.req.OptionsInfo;
import com.yoao.plugin.hl.dto.title.req.TitleStemAndAnalysisInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-21 13:22
 **/
@Schema(description = "投票信息")
@Data
public class VoteInfo {
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "题干")
    private TitleStemAndAnalysisInfo titleStemInfo;
    @Schema(description = "题型")
    private String titleType;
    @Schema(description = "可选数量")
    private Integer voteOptionNum;
    @Schema(description = "选项")
    private List<OptionsInfo> options;
    @Schema(description = "排序")
    private Integer sort;

}
