package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/11 17:40
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-09-11 17:40
 **/
@Schema(description = "课程关联试卷和问卷信息 返回参数")
@Data
public class RelevancePaperOrVoteInfoDTO {
    @Schema(description = "试卷或问卷编码")
    private String code;
    @Schema(description = "试卷或问卷版本编码")
    private String versionsCode;
    @Schema(description = "试卷或问卷名称")
    private String name;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "题目数量")
    private Integer titleNum;
    @Schema(description = "分值")
    private Integer score;
    @Schema(description = "答题人数")
    private String answerNum;
    @Schema(description = "点评人数")
    private Integer commentNum;
    @Schema(description = "未点评人数")
    private Integer noCommentNum;
    @Schema(description = "是否有主观题")
    private String isHaveSubjectivity;
    @Schema(description = "选题方式")
    private String chooseTitleType;
}
