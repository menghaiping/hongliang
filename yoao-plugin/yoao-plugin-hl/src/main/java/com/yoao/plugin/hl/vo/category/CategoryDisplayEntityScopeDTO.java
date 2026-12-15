package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * CategoryDisplayEntityScopeDTO
 * </p>
 *
 * @author myk
 * @since 2020-12-08
 */
@Data
@Schema(description = "CategoryDisplayEntityScopeDTO")
public class CategoryDisplayEntityScopeDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    @Schema(description = "id")
    private Long id;

    @Schema(description = "展示类目配置code")
    private String categoryDisplayConfigCode;

    @Schema(description = "内容类型")
    private String entityBizType;

    @Schema(description = "内容类型名称")
    private String entityBizTypeName;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;

    @Schema(description = "修改时间")
    private LocalDateTime gmtModified;

}
