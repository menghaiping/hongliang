package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/22 17:21
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-10-22 17:21
 **/
@Schema(description = "试卷问卷信息")
@Data
public class PaperOrVoteInfo implements Serializable {
    private static final long serialVersionUID = -4938964727631049415L;
    @Schema(description = "1试卷、2问卷")
    private String paperOrVoteType;
    @Schema(description = "试卷、问卷名称")
    private String paperOrVoteName;
    @Schema(description = "版本编码")
    private String versionsCode;
    @Schema(description = "是否立即显示答题成绩")
    private String isAnswerShowScore;
}
