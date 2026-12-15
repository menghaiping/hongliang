package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "Position list view")
public class PostListView {

    @Schema(description = "Position ID", example = "1")
    private Long id;

    @Schema(description = "Parent position ID", example = "0")
    private Long parentId;

    @Schema(description = "Parent position name", example = "Management")
    private String parentName;

    @Schema(description = "Position code", example = "general_manager")
    private String code;

    @Schema(description = "Position name", example = "General Manager")
    private String name;

    @Schema(description = "Sort order", example = "0")
    private Integer sortOrder;

    @Schema(description = "Status", example = "1")
    private Integer status;

    @Schema(description = "Remark", example = "Top-level position")
    private String remark;

    @Schema(description = "Created time")
    private LocalDateTime createTime;
}
