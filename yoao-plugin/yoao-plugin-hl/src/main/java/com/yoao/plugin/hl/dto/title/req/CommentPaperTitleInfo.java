package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/26 10:26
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
 * @create: 2024-12-26 10:26
 **/
@Schema(description = "点评信息")
@Data
public class CommentPaperTitleInfo {
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "点评")
    private String comment;
}
