package com.yoao.plugin.hl.vo.category;

import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * <p>
 * 查询当前节点下所有的子节点
 * </p>
 *
 * @author myk
 * @since 2021-05-18
 */

@EqualsAndHashCode(callSuper = true)
@Schema(description = "查询当前节点下所有的子节点")
@Data
public class GetCategoryTreeResp extends BaseVO {

    @Schema(description = "code")
    private String code;

    @Schema(description = "类目名称")
    private String categoryName;

    @Schema(description = "父code,顶级是 '0'")
    private String parentCode;

    @Schema(description = "pathName")
    private String pathName;

    @Schema(description = "子级")
    private List<GetCategoryTreeResp> children;


}
