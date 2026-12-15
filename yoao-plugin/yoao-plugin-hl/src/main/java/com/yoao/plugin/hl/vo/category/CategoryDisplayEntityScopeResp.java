package com.yoao.plugin.hl.vo.category;

import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 展示类目内容关联范围
 * </p>
 *
 * @author myk
 * @since 2020-12-08
 */

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "展示类目内容关联范围返回值")
public class CategoryDisplayEntityScopeResp extends BaseVO {

    private static final long serialVersionUID = 1L;

    @Schema(description = "内容类型")
    private String entityBizType;

    @Schema(description = "内容类型名称")
    private String entityBizTypeName;

    @Schema(description = "类目配置编号")
    private String categoryDisplayConfigCode;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;

    @Schema(description = "修改时间")
    private LocalDateTime gmtModified;
}
