package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-27 09:28
 **/
@Schema(description = "查看答题卡返回参数")
@Data
public class CheckAnswerCardResp implements Serializable {
    private static final long serialVersionUID = -7061877353154398819L;
    @Schema(description = "是否已答")
    private String isAnswer;
    @Schema(description = "题目编码")
    private String titleCode;
}
