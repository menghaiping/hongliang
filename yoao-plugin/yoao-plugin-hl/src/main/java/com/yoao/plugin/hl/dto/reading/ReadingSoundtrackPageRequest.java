package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "配乐分页请求")
public class ReadingSoundtrackPageRequest extends PageRequest {

    @Schema(description = "配乐标题")
    private String title;

    @Schema(description = "状态，父code：common_status")
    private String status;

    @Schema(description = "创建时间开始")
    private Long createTimeStartTimeStamp;

    @Schema(description = "创建时间结束")
    private Long createTimeEndTimeStamp;

    @Schema(description = "创建时间开始", hidden = true)
    private LocalDateTime createTimeStart;

    @Schema(description = "创建时间结束", hidden = true)
    private LocalDateTime createTimeEnd;


}
