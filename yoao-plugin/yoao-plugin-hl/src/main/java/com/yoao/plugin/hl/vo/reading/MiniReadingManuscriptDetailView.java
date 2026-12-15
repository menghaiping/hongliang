package com.yoao.plugin.hl.vo.reading;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @ClassName MiniReadingManuscriptDetailView
 * @Author CYS
 * @Date 2026/7/21 13:11
 * @Description
 **/
@Data
@Schema(description = "小程序朗读稿件视图")
public class MiniReadingManuscriptDetailView {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "编号", example = "code")
    private String code;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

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
}
