package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
@Schema(description = "Position tree node")
public class PostTreeNode {

    @Schema(description = "Position ID", example = "1")
    private Long id;

    @Schema(description = "Parent position ID", example = "0")
    private Long parentId;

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

    @Schema(description = "Children")
    private List<PostTreeNode> children = new ArrayList<PostTreeNode>();
}
