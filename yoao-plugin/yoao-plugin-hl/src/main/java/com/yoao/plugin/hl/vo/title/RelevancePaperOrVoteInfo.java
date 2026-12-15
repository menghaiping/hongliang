package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/11 17:03
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-09-11 17:03
 **/
@Schema(description = "课中作业详情 返回参数")
@Data
public class RelevancePaperOrVoteInfo {
    @Schema(description = "关联模块 字典值")
    private String relevanceModule;
    @Schema(description = "关联模块")
    private String relevanceModuleName;
    @Schema(description = "试卷或问卷编码")
    private String code;
    @Schema(description = "试卷或问卷版本编码")
    private String versionsCode;
    @Schema(description = "试卷或问卷名称")
    private String name;
    @Schema(description = "状态字典值")
    private String status;
    @Schema(description = "状态")
    private String statusName;
    @Schema(description = "题目数量")
    private Integer titleNum;
    @Schema(description = "分值")
    private String score;
    @Schema(description = "答题人数")
    private String answerNum;
    @Schema(description = "是否已推送")
    private String isPush;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "点评人数")
    private Integer commentNum;
    @Schema(description = "未点评人数")
    private Integer noCommentNum;
    @Schema(description = "答题人编码")
    private List<String> answerCustomerCodes;
    @Schema(description = "是否有主观题")
    private String isHaveSubjectivity;

}
