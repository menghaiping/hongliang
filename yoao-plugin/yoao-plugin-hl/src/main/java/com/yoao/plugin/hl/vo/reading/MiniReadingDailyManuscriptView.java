package com.yoao.plugin.hl.vo.reading;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @ClassName MiniReadingDailyManuscriptView
 * @Author CYS
 * @Date 2026/7/21 16:39
 * @Description
 **/
@Data
@Schema(description = "小程序能量朗读每日一读稿件视图")
public class MiniReadingDailyManuscriptView {

    @Schema(description = "稿件code")
    private String manuscriptCode;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "朗读稿件标题", example = "title")
    private String title;

    @Schema(description = "作者", example = "author")
    private String author;

    @Schema(description = "内容", example = "content")
    private String content;

    @Schema(description = "封面", example = "coverPath")
    private String coverPath;

    @Schema(description = "状态", example = "status")
    private String status;

    @Schema(description = "朗读次数")
    private Long readingTimes;

    @Schema(description = "最近朗读的人")
    private List<String> lastReadingUser;
}
