package com.yoao.plugin.hl.vo.category;

import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 展示类目关联列表
 * </p>
 *
 * @author myk
 * @since 2020-12-09
 */

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "展示类目关联列表返回")
public class GetCategoryDisplayAssociationListResp extends BaseVO {

    @Schema(description = "code")
    private String code;

    @Schema(description = "关联方式")
    private String joinType;

    @Schema(description = "关联方式，关联内容，关联类目")
    private String joinTypeName;

    @Schema(description = "内容类型   线下课程，线上课程/类目配置名称")
    private String entityType;

    @Schema(description = "内容类型   如果是关联实体则是(线上课程/线下课程/商品/...)  类目则是  展示类目/基础类目")
    private String entityTypeName;

    @Schema(description = "被关联的内容id,如果关联的是商品 则是商品id  课程id...")
    private Long entityId;

    @Schema(description = "被关联的内容code,如果关联的是商品 则是商品code  课程code...")
    private String entityCode;

    @Schema(description = "前端排序")
    private Integer sortNo;

    @Schema(description = "展示类目编号")
    private String categoryDisplayCode;

    //          《——————————————————————————————————————————————————————————————————————》

    @Schema(description = "关联内容的type, 单课组合课....，如果关联的是类目: 类目配置code,基础类目/展示类目")
    private String type;

    @Schema(description = "关联内容的type, 单课组合课....，如果关联的是类目: 此字段是类目配置名称,")
    private String typeName;

    @Schema(description = "名称    实体：关联的实体名称/类目：展示类目的名称")
    private String entityName;

    @Schema(description = "被关联的图片")
    private String image;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "状态")
    private String statusName;

    @Schema(description = "类目全路径名称")
    private String entityPathName;

}
