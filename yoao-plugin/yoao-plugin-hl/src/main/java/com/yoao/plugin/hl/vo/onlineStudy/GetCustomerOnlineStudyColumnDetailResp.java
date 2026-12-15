package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * <p>
 * 移动端-专栏详情
 * </p>
 *
 * @since 2026-10-14
 */
@Getter
@Setter
@ToString
@Tag(name = "移动端-专栏详情")
public class GetCustomerOnlineStudyColumnDetailResp {

    private static final long serialVersionUID = 1L;

    @Schema(description = "专栏编码")
    private String columnCode;

    @Schema(description = "课程标题")
    private String title;

    @Schema(description = "课程名称")
    private String name;

    @Schema(description = "主图")
    private String imgMain;

    @Schema(description = "简介")
    private String intro;

    @Schema(description = "课程详情")
    private String studyDetails;

    @Schema(description = "课程价格（分）")
    private Integer unitPrice;

    @Schema(description = "学科（类别）编码")
    private String categoryCode;

    @Schema(description = "学科（类别）名称")
    private String categoryName;

    @Schema(description = "总集数（按已上架的目录数量计算）")
    private Integer totalChapterNum;

    @Schema(description = "学习人数")
    private Integer learnUserNum;

    @Schema(description = "已学集数")
    private Integer learnedNum;

    @Schema(description = "已学百分比（0-100）")
    private Integer learnedPercent;

    @Schema(description = "客户对该专栏是否有权益")
    private Boolean hasEquity;

    @Schema(description = "该客户是否收藏了该专栏，yes_no_yes-是")
    private String isCollected;

    @Schema(description = "专栏音视频单课,表示学习到哪个单课")
    private String onlineStudySeq;

    @Schema(description = "该客户在该专栏的学习时长（秒）")
    private Long learnDurationTime;

    @Schema(description = "该客户在该专栏的学习完成次数，0未完成")
    private Integer learnCompleteCnt;

    @Schema(description = "该客户查看该专栏的次数")
    private Integer checkNum;

    @Schema(description = "目录（子集列表），按 sort_no 正序")
    private List<GetCustomerOnlineStudyColumnChapterResp> chapterList;

}
