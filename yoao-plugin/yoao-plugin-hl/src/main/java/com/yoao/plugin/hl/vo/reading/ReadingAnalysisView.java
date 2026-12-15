package com.yoao.plugin.hl.vo.reading;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "朗读音频解析视图")
public class ReadingAnalysisView {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "朗读音频解析编号", example = "code")
    private String code;

    @Schema(description = "朗读音频编号", example = "readingCode")
    private String readingCode;

    @Schema(description = "请求参数", example = "requestParam")
    private String requestParam;

    @Schema(description = "解析参数", example = "analysisParam")
    private String analysisParam;

    @Schema(description = "音频文字", example = "textContent")
    private String textContent;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

}
