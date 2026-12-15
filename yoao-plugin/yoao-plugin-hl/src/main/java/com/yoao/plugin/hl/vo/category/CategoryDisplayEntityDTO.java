package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * CategoryDisplayEntityDTO
 * </p>
 *
 * @author myk
 * @since 2020-12-09
 */
@Data
@Schema(description = "CategoryDisplayEntityDTO")
public class CategoryDisplayEntityDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    @Schema(description = "id")
    private Long id;

    @Schema(description = "code")
    private String code;

    @Schema(description = "字典关联类型内容、类目")
    private String joinType;

    @Schema(description = "关联方式，关联内容，关联类目")
    private String joinTypeName;

    @Schema(description = "字典内容类型具体内容+类目")
    private String entityType;

    @Schema(description = "内容类型   线下课程，线上课程/类目配置名称")
    private String entityTypeName;

    @Schema(description = "内容ID")
    private Long entityId;

    @Schema(description = "内容编号")
    private String entityCode;

    @Schema(description = "内容排序序号")
    private Integer sortNo;

    @Schema(description = "展示类目编号")
    private String categoryDisplayCode;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    @Schema(description = "类目全路径名称")
    private String entityPathName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "最后操作时间")
    private LocalDateTime updateTime;
}
