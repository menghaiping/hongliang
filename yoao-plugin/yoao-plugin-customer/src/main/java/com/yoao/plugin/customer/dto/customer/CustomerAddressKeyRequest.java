package com.yoao.plugin.customer.dto.customer;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户地址信息表主键请求")
public class CustomerAddressKeyRequest extends BaseRequest {

    @NotNull
    @IdValue
    @Schema(description = "id", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

}
