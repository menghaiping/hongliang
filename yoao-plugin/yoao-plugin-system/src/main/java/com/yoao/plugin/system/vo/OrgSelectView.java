package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "组织下拉列表视图")
public class OrgSelectView {

    @Schema(description = "组织 ID", example = "1")
    private Long id;

    @Schema(description = "组织编码", example = "head_office")
    private String code;

    @Schema(description = "组织名称", example = "技术部")
    private String name;

    @Schema(description = "经纬度", example = "116.407526,39.904030")
    private String coordinates;

    @Schema(description = "排序值", example = "0")
    private Integer sortOrder;
}
