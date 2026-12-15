package com.yoao.plugin.hl.dto.title.req;
import com.yoao.plugin.hl.vo.title.ByRelevanceOptionInfoResp;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-13 13:24
 **/
@Schema(description = "添加问卷请求参数")
@Data
public class VoteScoreInfo {
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "版本号")
    private String titleVersionsCode;
    @Schema(description = "选择数量")
    private Integer voteOptionNum;
    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer sort;
    @Schema(description = "选项")
    private List<OptionsInfo> options;
    @Schema(description = "题干")
    private TitleStemAndAnalysisInfo titleStemInfo;
    @Schema(description = "题型")
    private String titleType;
    @Schema(description = "被关联的选项信息,新增，修改不用传")
    private List<ByRelevanceOptionInfoResp> byRelevanceOptionInfoRespList;
}
