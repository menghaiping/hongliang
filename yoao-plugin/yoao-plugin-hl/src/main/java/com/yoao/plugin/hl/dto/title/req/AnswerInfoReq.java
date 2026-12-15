package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-27 10:58
 **/
@Schema(description = "作答信息请求参数")
@Data
public class AnswerInfoReq extends BaseRequest {
    private static final long serialVersionUID = -3683910382143346019L;
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "版本号")
    private String titleVersionsCode;
    @Schema(description = "客户答案")
    private List<String> customerAnswers;
    @Schema(description = "试卷编码")
    private String paperCode;
}
