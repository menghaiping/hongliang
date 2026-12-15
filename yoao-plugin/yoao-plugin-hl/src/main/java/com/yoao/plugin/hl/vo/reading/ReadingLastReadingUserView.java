package com.yoao.plugin.hl.vo.reading;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @ClassName ReadingLastReadingUserView
 * @Author CYS
 * @Date 2026/7/23 12:51
 * @Description
 **/
@Data
@Schema(description = "朗读最后朗读人视图")
public class ReadingLastReadingUserView {

    @Schema(description = "阅读人名字")
    private String name;

    @Schema(description = "关联稿件code", example = "manuscriptCode")
    private String manuscriptCode;
}
