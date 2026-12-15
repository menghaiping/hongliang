package com.yoao.plugin.hl.vo.category;

import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * <p>
 * 展示类目
 * </p>
 *
 * @author myk
 * @since 2020-12-08
 */

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "展示类目返回值")
public class GetCategoryDisplayResp extends BaseVO {

    @Schema(description = "code")
    private String code;

    @Schema(description = "类目配置编号")
    private String categoryConfigCode;

    @Schema(description = "类目名称")
    private String categoryName;

    @Schema(description = "是否有叶子节点")
    private String isLeaf;

    @Schema(description = "父编码")
    private String parentCode;

    @Schema(description = "图标")
    private String imgIcon;


    @Schema(description = "子类目")
    private List<GetCategoryDisplayResp> children;
}
