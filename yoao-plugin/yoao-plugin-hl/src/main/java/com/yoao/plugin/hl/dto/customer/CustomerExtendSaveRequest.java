package com.yoao.plugin.hl.dto.customer;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户业务数据拓展表保存请求")
public class CustomerExtendSaveRequest extends BaseRequest {

    @Schema(description = "最新选中的校区")
    @NotBlank(message = "最新选中的校区不能为空")
    private String latestChoiceCampus;

}
