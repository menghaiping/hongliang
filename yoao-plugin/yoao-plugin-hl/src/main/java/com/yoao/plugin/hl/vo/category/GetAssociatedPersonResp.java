package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 基础类目/展示类目 查询关联者
 * </p>
 *
 * @author myk
 * @since 2021-10-12
 */

@Data
@Schema(description = "基础类目/展示类目 查询关联者")
public class GetAssociatedPersonResp implements Serializable {
    protected static final long serialVersionUID = 202110121407L;

    @Schema(description = "展示类目配置code")
    private String categoryDisplayConfigCode;

    @Schema(description = "展示类目code")
    private String categoryDisplayCode;

    @Schema(description = "展示类目配置名称")
    private String categoryDisplayConfigName;

    @Schema(description = "展示类目名称")
    private String categoryDisplayName;

    @Schema(description = "展示类目配置状态")
    private String categoryDisplayConfigStatus;

    @Schema(description = "展示类目配置状态名称")
    private String categoryDisplayConfigStatusName;


}
