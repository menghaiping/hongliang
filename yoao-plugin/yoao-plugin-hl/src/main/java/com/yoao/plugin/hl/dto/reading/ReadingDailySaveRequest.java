package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "能量朗读每日一读保存请求")
public class ReadingDailySaveRequest extends BaseRequest {

    @IdValue
    @Schema(description = "主键，修改必穿")
    private Long id;

    @NotNull
    @Schema(description = "日期时间戳")
    private Long dayDateTimestamp;

    @Schema(description = "日期", hidden = true)
    private LocalDate dayDate;

    @NotEmpty
    @Schema(description = "稿件信息")
    private List<ReadingDailyManuscriptSaveRequest> manuscriptList;


}
