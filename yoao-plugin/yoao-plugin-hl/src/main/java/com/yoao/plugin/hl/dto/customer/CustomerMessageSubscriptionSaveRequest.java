package com.yoao.plugin.hl.dto.customer;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户消息订阅表保存请求")
public class CustomerMessageSubscriptionSaveRequest extends BaseRequest {

    @NotNull
    @Schema(description = "消息类型,父字典：17851996802480001476954")
    private List<String> messageTypes;


}
