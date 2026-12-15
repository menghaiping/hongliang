package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 培训机构列表页卡片响应（对标参考站「河南专升本培训机构」列表）
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
@Schema(description = "培训机构列表页卡片")
public class GetTrainingBrandListResp {

    @Schema(description = "机构ID，跳详情页用")
    private Long id;

    @Schema(description = "机构/品牌名称")
    private String institutionName;

    @Schema(description = "工商主体")
    private String businessEntity;

    @Schema(description = "品牌 logo 图片地址；为空时前端用名称首字占位")
    private String logoUrl;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "开课地区，已拆成单个城市")
    private List<String> regions;

    @Schema(description = "开设科目，已拆成原子科目名")
    private List<String> courses;

    @Schema(description = "校区数量")
    private Integer campusCount;

    @Schema(description = "已收录年数")
    private Integer yearsOnboard;

    @Schema(description = "站内排序权重，小的靠前")
    private Integer stationOrder;
}
