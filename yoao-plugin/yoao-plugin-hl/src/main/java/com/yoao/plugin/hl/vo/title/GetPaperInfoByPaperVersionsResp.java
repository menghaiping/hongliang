package com.yoao.plugin.hl.vo.title;
/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/14 9:19
 */


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-09-14 09:19
 **/
@Schema(description = "根据试卷版本编码获取此试卷基本信息返回参数")
@Data
public class GetPaperInfoByPaperVersionsResp implements Serializable {
    private static final long serialVersionUID = -3715326149199581107L;
    @Schema(description = "试卷版本编码")
    private String code;

    @Schema(description = "试卷名称")
    private String paperName;

    @Schema(description = "是否展示答题说明")
    private String explain;

    @Schema(description = "题目显示（分不分页）")
    private String titleShow;

    @Schema(description = "答题时间")
    private Long answerTime;

    @Schema(description = "是否立即显示答题成绩")
    private String isAnswerShowScore;

    @Schema(description = "是否跳过答题")
    private String isJump;

    @Schema(description = "是否支持重新答题")
    private String isAgainAnswer;

    @Schema(description = "分值")
    private Integer score;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "其他配置")
    private String otherConfiguration;

    @Schema(description = "是否配置答题说明")
    private String isConfigurationExplain;

    @Schema(description = "是否配置答题时间")
    private String isConfigurationTime;

    @Schema(description = "试卷编码")
    private String paperCode;
}
