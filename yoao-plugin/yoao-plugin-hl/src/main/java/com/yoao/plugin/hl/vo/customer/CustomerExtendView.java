package com.yoao.plugin.hl.vo.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "客户业务数据拓展表视图")
public class CustomerExtendView {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "编码", example = "code")
    private String code;

    @Schema(description = "最新选中的校区", example = "latestChoiceCampus")
    private String latestChoiceCampus;

    @Schema(description = "create_time")
    private LocalDateTime createTime;

    @Schema(description = "update_time")
    private LocalDateTime updateTime;

    @Schema(description = "create_by")
    private Long createBy;

    @Schema(description = "update_by")
    private Long updateBy;

    @Schema(description = "客户code", example = "customerCode")
    private String customerCode;

}
