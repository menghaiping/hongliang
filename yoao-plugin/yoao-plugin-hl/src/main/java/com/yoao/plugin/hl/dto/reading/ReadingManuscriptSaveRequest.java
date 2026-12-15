package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "朗读稿件保存请求")
public class ReadingManuscriptSaveRequest extends BaseRequest {


    @Schema(description = "朗读稿件id, 新增时不传, 修改时传")
    private Long id;

    @NotBlank
    @Schema(description = "朗读稿件标题")
    private String title;

    @NotBlank
    @Schema(description = "作者")
    private String author;

    @NotBlank
    @Schema(description = "内容")
    private String content;

    @Schema(description = "封面")
    private String coverPath;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "朗读次数", hidden = true)
    private Long readingTimes;

}
