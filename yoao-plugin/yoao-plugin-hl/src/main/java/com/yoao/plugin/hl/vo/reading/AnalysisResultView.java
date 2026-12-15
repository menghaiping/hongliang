package com.yoao.plugin.hl.vo.reading;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName AnalysisResultView
 * @Author CYS
 * @Date 2026/8/31 15:20
 * @Description
 **/
@Data
@NoArgsConstructor
@Schema(description = "解析音频信息返回")
public class AnalysisResultView {

    @Schema(description = "结果是否正常解析")
    private Boolean isSuccess;

    @Schema(description = "解析结果")
    private String result;

    public AnalysisResultView(Boolean isSuccess, String result) {
        this.isSuccess = isSuccess;
        this.result = result;
    }

}
