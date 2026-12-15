package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-21 15:12
 **/
@Schema(description = "设置题目分值请求参数")
@Data
public class SetTitleScoreReq extends BaseRequest {
    private static final long serialVersionUID = -1088771735412001501L;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "分值")
    private Double score;
}
