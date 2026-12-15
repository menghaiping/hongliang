package com.yoao.plugin.hl.vo.reading;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "每日一读稿件视图")
public class ReadingDailyManuscriptView {

    @Schema(description = "关联每日一读code", example = "dailyCode")
    private String dailyCode;

    @Schema(description = "关联稿件code", example = "manuscriptCode")
    private String manuscriptCode;

    @Schema(description = "关联稿件名字", example = "manuscriptName")
    private String manuscriptName;

    @Schema(description = "排序")
    private Integer sort;

}
