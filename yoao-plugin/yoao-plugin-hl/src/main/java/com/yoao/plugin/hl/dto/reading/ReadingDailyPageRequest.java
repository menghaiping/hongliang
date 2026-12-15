package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "朗读每日一读分页请求")
public class ReadingDailyPageRequest extends PageRequest {

    @Schema(description = "日期时间戳")
    private Long dayDateTimestamp;

    @Schema(description = "日期", hidden = true)
    private LocalDate dayDate;

}
