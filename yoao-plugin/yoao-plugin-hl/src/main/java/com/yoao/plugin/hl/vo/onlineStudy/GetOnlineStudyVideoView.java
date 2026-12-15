package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * <p>
 * 线上课程-音视频资源
 * </p>
 *
 * @author xl
 * @since 2020-09-15
 */
@Getter
@Setter
@ToString
@Tag(name = "线上课程 -音视频资源")
public class GetOnlineStudyVideoView implements Serializable {
    private static final long serialVersionUID = 5357513938009983220L;

    @Schema(description = "课程编码")
    private String onlineStudyCode;

    @Schema(description = "预告片资源")
    private String trailerMedia;

    @Schema(description = "正片资源")
    private String positiveMedia;

    @Schema(description = "音视频时长")
    private Long mediaTime;

    @Schema(description = "免费时长")
    private Integer freeTime;

    @Schema(description = "字典资源存储类型，链接、videoId")
    private String mediaResourceType;

    @Schema(description = "资源类型")
    private String mediaType;
}
