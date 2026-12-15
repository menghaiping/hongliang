package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.FlagValue;
import com.yoao.boot.validation.IdValue;
import com.yoao.boot.permission.model.DataPermissionType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class DataRoleSaveRequest extends BaseRequest {
    @IdValue
    private Long id;
    @NotBlank
    private String name;
    @FlagValue
    private Integer status = 1;
    private String remark;
    private List<PermissionItem> permissions;

    @Data
    public static class PermissionItem {
        @NotBlank
        private String code;
        private DataPermissionType type;
    }
}
