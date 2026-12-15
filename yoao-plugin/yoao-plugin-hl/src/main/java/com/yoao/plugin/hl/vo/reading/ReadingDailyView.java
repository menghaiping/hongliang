package com.yoao.plugin.hl.vo.reading;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "每日一读")
public class ReadingDailyView {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "code", example = "code")
    private String code;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "日期")
    private LocalDate dayDate;

    @Schema(description = "稿件信息")
    private List<ReadingDailyManuscriptView> manuscriptList;

    @Schema(description = "状态")
    private String status;

}
