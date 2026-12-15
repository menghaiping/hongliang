package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/8/7 16:36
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
 * @create: 2025-08-07 16:36
 **/
@Schema(description = "获取试卷或问卷名称返回参数")
@Data
public class PaperOrVoteNameDTO implements Serializable {
    @Schema(description = "试卷或问卷名称")
    private String paperOrVoteName;
    @Schema(description = "版本编码")
    private String versionsCode;
    @Schema(description = "试卷或问卷 1试卷、2问卷")
    private Integer paperOrVoteType;
}
