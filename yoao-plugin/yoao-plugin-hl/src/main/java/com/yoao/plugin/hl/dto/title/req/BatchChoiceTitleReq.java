package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-12 15:01
 **/
@Schema(description = "选择题目---批量添加 请求参数")
@Data
public class BatchChoiceTitleReq extends BaseRequest {
    private static final long serialVersionUID = 8497630779039075129L;
    @Schema(description = "题目信息")
    private List<BatchChoiceTitle> batchChoiceTitle;
    @Schema(description = "所属模块,试卷、问卷  父：117260403689038888565930", requiredMode = Schema.RequiredMode.REQUIRED)
    private String belongModule;
}
