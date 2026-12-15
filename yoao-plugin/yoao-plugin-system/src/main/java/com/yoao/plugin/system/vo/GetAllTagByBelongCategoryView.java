package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "按类目获取所有标签")
public class GetAllTagByBelongCategoryView {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "父编码")
    private String parentCode;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "树节点路径")
    private String treeNode;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "标签信息")
    private List<TagInfoView> tagInfoViews;

    @Schema(description = "子节点")
    private List<GetAllTagByBelongCategoryView> children = new ArrayList<>();
}
