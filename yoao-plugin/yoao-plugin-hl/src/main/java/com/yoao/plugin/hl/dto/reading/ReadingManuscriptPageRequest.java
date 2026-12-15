package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "朗读稿件分页请求")
public class ReadingManuscriptPageRequest extends PageRequest {

    @Schema(description = "编号")
    private String code;

    @Schema(description = "朗读稿件标题")
    private String title;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间开始")
    private Long createTimeStartTimeStamp;

    @Schema(description = "创建时间结束")
    private Long createTimeEndTimeStamp;

    @Schema(description = "创建时间开始", hidden = true)
    private LocalDateTime createTimeStart;

    @Schema(description = "创建时间结束", hidden = true)
    private LocalDateTime createTimeEnd;

    @Schema(description = "排除编号集合")
    private List<String> excludeCodes;


}
