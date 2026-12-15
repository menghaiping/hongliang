package com.yoao.plugin.customer.dto.customer;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户机构关联表分页请求")
public class CustomerOrgPageRequest extends PageRequest {

    @Schema(description = "客户code")
    private String customerCode;

    @Schema(description = "客户机构关联表编码")
    private String code;

    @Schema(description = "机构编码")
    private String orgCode;

}
