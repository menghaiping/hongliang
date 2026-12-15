package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "朗读音频解析数据表保存请求")
public class ReadingAnalysisSaveRequest extends BaseRequest {

    @IdValue
    @Schema(description = "id", example = "1")
    private Long id;

    @Schema(description = "朗读音频解析编号")
    private String code;

    @Schema(description = "朗读音频编号")
    private String readingCode;

    @Schema(description = "请求参数")
    private String requestParam;

    @Schema(description = "解析参数")
    private String analysisParam;

    @Schema(description = "音频文字")
    private String textContent;

}
