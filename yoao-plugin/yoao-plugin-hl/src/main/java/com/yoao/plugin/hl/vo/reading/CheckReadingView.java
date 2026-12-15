package com.yoao.plugin.hl.vo.reading;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @ClassName CheckReadingView
 * @Author CYS
 * @Date 2026/8/31 16:00
 * @Description
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@Schema(description = "解析音频信息返回")
public class CheckReadingView extends AnalysisResultView{

    @Schema(description = "敏感词检测返回信息")
    private SensitiveResultView sensitiveResult;
}
