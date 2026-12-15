package com.yoao.plugin.hl.vo.reading;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 解析音频信息返回
 */
@Data
@NoArgsConstructor
@Schema(description = "解析音频信息返回")
public class AudioAnalysisView implements Serializable {

    @Schema(description = "开始时间")
    @JSONField(name = "start_time")
    private String startTime;

    @Schema(description = "序列号")
    private Integer line;

    @Schema(description = "结束时间")
    @JSONField(name = "end_time")
    private String endTime;

    @Schema(description = "解析的音频内容")
    private String text;

}
