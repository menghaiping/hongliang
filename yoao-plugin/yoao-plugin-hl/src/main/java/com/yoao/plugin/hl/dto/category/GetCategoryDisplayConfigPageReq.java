package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 展示类目配置列表
 * </p>
 *
 * @author myk
 * @since 2020-12-07
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "展示类目配置列表请求")
public class GetCategoryDisplayConfigPageReq extends PageRequest {

    @Schema(description = "类目名称")
    private String name;

    @Schema(description = "类目状态")
    private String status;

    @Schema(description = "类目类型,父code: 1202012081414008888841600")
    private String categoryType;

}