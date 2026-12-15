package com.yoao.plugin.api.system.user;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.IdListValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Sync User request")
public class SyncUserRequest extends BaseRequest {

    @NotBlank
    @Schema(description = "姓名", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank
    @Schema(description = "业务编码（如：教师编码）", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "头像", example = "https://example.com/avatar.png")
    private String avatar;

    @NotEmpty
    @IdListValue
    @Schema(description = "所属校区", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> orgIds;

    @Schema(description = "用户编码", example = "TSY11111")
    private String userCode;
}