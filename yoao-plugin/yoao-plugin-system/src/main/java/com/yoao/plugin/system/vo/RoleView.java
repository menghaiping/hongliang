package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
@Schema(description = "Role view")
public class RoleView {

    @Schema(description = "Role ID", example = "1")
    private Long id;

    @Schema(description = "Role name", example = "Administrator")
    private String name;

    @Schema(description = "Role code", example = "admin")
    private String code;

    @Schema(description = "Sort order", example = "0")
    private Integer sortOrder;

    @Schema(description = "Status", example = "1")
    private Integer status;

    @Schema(description = "Remark", example = "System administrator")
    private String remark;

    @Schema(description = "Created at")
    private LocalDateTime createTime;

    @Schema(description = "Granted menu IDs")
    private List<Long> menuIds;
}