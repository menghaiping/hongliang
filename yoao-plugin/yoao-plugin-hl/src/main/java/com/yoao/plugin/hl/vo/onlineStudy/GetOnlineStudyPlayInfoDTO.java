package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 移动端-单课播放信息（单课 + 播放资源 + 所属专栏 + 主图，一条联表查询结果）
 * </p>
 *
 * @since 2026-10-22
 */
@Data
@Tag(name = "GetOnlineStudyPlayInfoDTO", description = "移动端-单课播放信息")
public class GetOnlineStudyPlayInfoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "单课编码")
    private String onlineStudyCode;

    @Schema(description = "所属专栏编码")
    private String columnCode;

    @Schema(description = "主图")
    private String imgMain;

    @Schema(description = "所属专栏现价（分）")
    private Integer columnUnitPrice;

    @Schema(description = "所属专栏状态（上架/下架）")
    private String columnStatus;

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

}
