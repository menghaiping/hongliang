package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <p>
 * 移动端-专栏详情-目录（子集/章节）
 * </p>
 *
 * @since 2026-10-14
 */
@Getter
@Setter
@ToString
@Tag(name = "移动端-专栏详情-目录")
public class GetCustomerOnlineStudyColumnChapterResp {

    private static final long serialVersionUID = 1L;

    @Schema(description = "子集（章节）编码")
    private String chapterCode;

    @Schema(description = "子集（章节）标题")
    private String chapterTitle;

    @Schema(description = "第几节，按目录顺序从 1 开始")
    private Integer seq;

    @Schema(description = "音视频时长（秒）")
    private Long mediaTime;

    @Schema(description = "音视频类型")
    private String mediaType;

    @Schema(description = "字典资源存储类型：链接、videoId")
    private String mediaResourceType;

    @Schema(description = "免费时长（秒）")
    private Integer freeTime;

    @Schema(description = "已学百分比（0-100）")
    private Integer learnedPercent;

    @Schema(description = "是否是最近播放的子集（没有学习记录时为第一集），yes_no_yes-是")
    private String isCurrent;

}
