package com.yoao.plugin.hl.dto.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author cc
 * @description:
 * @date 2026/9/16 14:22
 */
@Getter
@Setter
@ToString
@Schema(description = "线上课程详情--音视频")
public class AddOnlineStudyVideoReq extends AddOnlineStudyReq {

    private static final long serialVersionUID = 7955014189432034532L;

    @Schema(description = "正片资源", required = true)
    private String positiveMedia;

    @Schema(description = "预告片资源")
    private String trailerMedia;

    @Schema(description = "免费时长")
    private Integer freeTime;

    @Schema(description = "音视频时长/开课时长")
    private Long mediaTime;

    @Schema(description = "音视频类型,父code:1202101271703258888390276")
    private String mediaType;

    @Schema(description = "典默认显示类型，同字典资源类型音频、视频,父code:1202101271703258888390276")
    private String defaultPlay;

    @Schema(description = "字典资源存储类型，链接、videoId,父code:116280460480848888157423")
    private String mediaResourceType;

    @Schema(description = "素材编码")
    private String materialCode;

}
