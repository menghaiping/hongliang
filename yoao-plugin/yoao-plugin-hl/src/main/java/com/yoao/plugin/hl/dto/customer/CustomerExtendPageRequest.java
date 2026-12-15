package com.yoao.plugin.hl.dto.customer;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户业务数据拓展表分页请求")
public class CustomerExtendPageRequest extends PageRequest {

    @Schema(description = "编码")
    private String code;

    @Schema(description = "在读阶段")
    private String education;

    @Schema(description = "所属校区，用逗号隔")
    private String graduateSchool;

    @Schema(description = "最新选中的校区")
    private String latestChoiceCampus;

    @Schema(description = "总课时数")
    private Long totalClassNum;

    @Schema(description = "剩余课时数")
    private Long leftClassNum;

    @Schema(description = "客户code")
    private String customerCode;

}
