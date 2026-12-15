package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/13 14:05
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
 * @create: 2024-09-13 14:05
 **/
@Schema(description = "添加作业列表 请求参数")
@Data
public class TestPaperAndVoteInfo {
    @Schema(description = "试卷、问卷版本编码")
    private String versionsCode;
    @Schema(description = "所属模块 父：117260403689038888565930")
    private String belongModule;
    @Schema(description = "排序")
    private Integer sort;
}
