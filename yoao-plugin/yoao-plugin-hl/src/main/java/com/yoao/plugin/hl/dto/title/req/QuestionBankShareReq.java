package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "题库分享海报 请求参数")
@Data
public class QuestionBankShareReq extends BaseRequest {

    @Schema(description = "作业版本号编码")
    private String code;

    @Schema(description = "课期编码")
    private String offlineLessonCode;

}
