package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * CategoryDisplayOrganizationScopeDTO
 * </p>
 *
 * @author myk
 * @since 2020-12-07
 */
@Data
@Schema(description = "CategoryDisplayOrganizationScopeDTO")
public class CategoryDisplayBusinessSegmentScopeDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    @Schema(description = "id")
    private Long id;

    @Schema(description = "业务板块编号")
    private String businessSegmentCode;

    @Schema(description = "业务板块名称")
    private String businessSegmentName;

    @Schema(description = "类目配置编号")
    private String categoryDisplayConfigCode;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "修改时间")
    private LocalDateTime updateTime;


}
