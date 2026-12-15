package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 培训机构详情页响应（对标参考站「1+1专升本」这类品牌详情页）
 * </p>
 * <p>
 * 数据现状：机构表只有一张，没有校区子表、没有图片库、没有访问日志。
 * 所以校区靠解析 detailed_address 得到，实景图与浏览量暂缺（返回空数组 / null），
 * 页面按是否有值决定是否渲染对应区块。
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
@Schema(description = "培训机构详情页响应")
public class GetTrainingBrandDetailResp {

    @Schema(description = "机构ID")
    private Long id;

    @Schema(description = "机构/品牌名称，页面标题")
    private String institutionName;

    @Schema(description = "工商主体，页面「机构名称」一行")
    private String businessEntity;

    @Schema(description = "品牌 logo 图片地址")
    private String logoUrl;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "官方网站")
    private String officialWebsite;

    @Schema(description = "品牌介绍长文本")
    private String institutionIntro;

    @Schema(description = "已收录年数，页面「已收录 N 年」")
    private Integer yearsOnboard;

    @Schema(description = "开课地区，已拆成单个城市")
    private List<String> regions;

    @Schema(description = "开设科目汇总，已拆成原子科目名")
    private List<String> courses;

    @Schema(description = "校区列表，用于「开课地区」手风琴")
    private List<Campus> campuses;

    @Schema(description = "实景展示图片；当前库内无图片数据，固定为空数组")
    private List<String> photos;

    @Schema(description = "浏览量统计；当前库内无访问日志，固定为 null")
    private VisitStats visitStats;

    @Schema(description = "是否查到该机构")
    private Boolean hasData;

    @Data
    @Schema(description = "校区")
    public static class Campus {

        @Schema(description = "序号，从 1 开始，按城市分组后编号")
        private Integer seq;

        @Schema(description = "城市，如「郑州」；源数据未带城市前缀时为 null")
        private String city;

        @Schema(description = "校区名称，如「河南1+1专升本旗舰校区」；源数据未带时为 null")
        private String campusName;

        @Schema(description = "联系电话，源数据是机构级电话，各校区共用")
        private String contactPhone;

        @Schema(description = "详细地址")
        private String address;
    }

    @Data
    @Schema(description = "浏览量统计")
    public static class VisitStats {

        @Schema(description = "今日浏览人数")
        private Integer today;

        @Schema(description = "一周浏览人数")
        private Integer week;

        @Schema(description = "一月浏览人数")
        private Integer month;

        @Schema(description = "半年浏览人数")
        private Integer halfYear;
    }
}
