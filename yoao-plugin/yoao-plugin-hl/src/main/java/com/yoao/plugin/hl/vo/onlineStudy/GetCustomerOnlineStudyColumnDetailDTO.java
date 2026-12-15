package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 移动端-专栏详情：一行一个子集（章节）
 * </p>
 *
 * @since 2026-10-14
 */
@Data
@Tag(name = "GetCustomerOnlineStudyColumnDetailDTO", description = "移动端-专栏详情-子集（章节）")
public class GetCustomerOnlineStudyColumnDetailDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "子集（章节）编码")
    private String chapterCode;

    @Schema(description = "子集（章节）标题")
    private String chapterTitle;

    @Schema(description = "子集排序号")
    private Integer sortNo;

    @Schema(description = "音视频时长（秒）")
    private Long mediaTime;

    @Schema(description = "音视频类型")
    private String mediaType;

    @Schema(description = "字典资源存储类型：链接、videoId")
    private String mediaResourceType;

    @Schema(description = "免费时长（秒）")
    private Integer freeTime;

    @Schema(description = "该客户在该子集的学习时长（秒）")
    private Long learnDurationTime;

    @Schema(description = "该客户在该子集的学习完成次数，0未完成")
    private Integer learnCompleteCnt;

    @Schema(description = "该客户最近学习该子集的时间")
    private LocalDateTime lastLearnTime;

}
