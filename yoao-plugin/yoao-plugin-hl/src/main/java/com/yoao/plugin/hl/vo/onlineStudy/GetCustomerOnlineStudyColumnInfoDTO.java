package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 移动端-专栏详情：专栏信息（单条）
 * </p>
 *
 * @since 2026-10-14
 */
@Data
@Tag(name = "GetCustomerOnlineStudyColumnInfoDTO", description = "移动端-专栏详情-专栏信息")
public class GetCustomerOnlineStudyColumnInfoDTO implements Serializable {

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

    @Schema(description = "学习人数")
    private Integer learnUserNum;

    @Schema(description = "专栏音视频单课,表示学习到哪个单课")
    private String onlineStudySeq;

    @Schema(description = "该客户在该专栏的学习时长（秒）")
    private Long learnDurationTime;

    @Schema(description = "该客户在该专栏的学习完成次数，0未完成")
    private Integer learnCompleteCnt;

    @Schema(description = "该客户查看该专栏的次数")
    private Integer checkNum;

    @Schema(description = "该客户是否收藏了该专栏，yes_no_yes-是")
    private String isCollected;

}
