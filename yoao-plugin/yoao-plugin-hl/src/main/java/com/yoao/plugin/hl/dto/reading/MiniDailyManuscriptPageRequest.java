package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * @ClassName MiniDailyManuscriptPageRequest
 * @Author CYS
 * @Date 2026/7/21 16:37
 * @Description
 **/
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "小程序能量朗读每日一读分页请求")
public class MiniDailyManuscriptPageRequest extends PageRequest {

    @NotNull
    @Schema(description = "日期时间戳")
    private Long dayDateTimestamp;

    @Schema(description = "日期", hidden = true)
    private LocalDate dayDate;

}
