package com.yoao.plugin.hl.vo.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "客户归属视图")
public class CustomerBelongView {

    @Schema(description = "归属人员表编码", example = "code")
    private String code;

    @Schema(description = "归属人员编码", example = "belongEmployeeCode")
    private String belongEmployeeCode;

    @Schema(description = "归属人员名称", example = "belongEmployeeName")
    private String belongEmployeeName;

    @Schema(description = "归属人员类型", example = "belongEmployeeType")
    private String belongEmployeeType;

    @Schema(description = "客户编码", example = "customerCode")
    private String customerCode;

    @Schema(description = "归属人员手机", example = "belongEmployeePhone")
    private String belongEmployeePhone;

    @Schema(description = "归属机构编码", example = "orgCode")
    private String orgCode;

    @Schema(description = "归属机构名称", example = "orgName")
    private String orgName;

    @Schema(description = "锁定状态编码", example = "belongLockStatus")
    private String belongLockStatus;

    @Schema(description = "锁定状态名称", example = "belongLockStatusName")
    private String belongLockStatusName;

}
