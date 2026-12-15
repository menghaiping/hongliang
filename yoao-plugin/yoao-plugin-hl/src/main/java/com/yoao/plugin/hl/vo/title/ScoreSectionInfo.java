package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-25 08:37
 **/
@Schema(description = "题目统计返回参数")
@Data
public class ScoreSectionInfo {
    @Schema(description = "区间")
    private String score;

    @Schema(description = "人数")
    private Long num;
}
