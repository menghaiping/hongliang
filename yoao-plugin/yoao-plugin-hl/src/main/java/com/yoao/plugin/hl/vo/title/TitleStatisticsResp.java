package com.yoao.plugin.hl.vo.title;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-22 17:25
 **/
@Schema(description = "题目统计返回参数")
@Data
public class TitleStatisticsResp extends BaseRequest {
    private static final long serialVersionUID = -2240066550327797430L;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷版本")
    private String paperVersionsCode;
    @Schema(description = "试卷名称")
    private String paperName;
    @Schema(description = "人数")
    private Integer answerNum;
    @Schema(description = "平均成绩")
    private Integer averageScores;
    @Schema(description = "分值区间信息")
    private List<ScoreSectionInfo> scoreSectionInfoList;
    @Schema(description = "题目选择信息")
    private List<TitleStatisticsInfo> titleStatisticsInfoList;

}
