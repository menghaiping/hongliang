package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "朗读音频解析数据表分页请求")
public class ReadingAnalysisPageRequest extends PageRequest {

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
