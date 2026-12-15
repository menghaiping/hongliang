package com.yoao.plugin.hl.vo.category;

import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 获取类目
 * </p>
 *
 * @author myk
 * @since 2021-05-27
 */

@EqualsAndHashCode(callSuper = true)
@Schema(description = "获取类目")
@Data
public class GetCategoryListResp extends BaseVO {

    @Schema(description = "code")
    private String code;

    @Schema(description = "类目名称")
    private String categoryName;

    @Schema(description = "父code,顶级是 '0'")
    private String parentCode;

    @Schema(description = "pathName")
    private String pathName;
}
