package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <p>
 * 移动端-单课播放信息（播放地址 + 是否有专栏权益）
 * </p>
 *
 * @since 2026-10-14
 */
@Getter
@Setter
@ToString
@Tag(name = "移动端-单课播放信息")
public class GetOnlineStudyPlayInfoResp {

    private static final long serialVersionUID = 1L;

    @Schema(description = "单课编码")
    private String onlineStudyCode;

    @Schema(description = "所属专栏编码")
    private String columnCode;

    @Schema(description = "音视频时长（秒）")
    private Long mediaTime;

    @Schema(description = "正片资源（播放地址）")
    private String positiveMedia;

    @Schema(description = "预告片资源")
    private String trailerMedia;

    @Schema(description = "音视频类型")
    private String mediaType;

    @Schema(description = "字典资源存储类型：链接、videoId")
    private String mediaResourceType;

    @Schema(description = "免费时长（秒）")
    private Integer freeTime;

    @Schema(description = "客户对该专栏是否有权益")
    private Boolean hasEquity;

    @Schema(description = "主图")
    private String imgMain;

    @Schema(description = "所属专栏现价（分）")
    private Integer columnUnitPrice;
}
