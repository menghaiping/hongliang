package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 获取音视频课程修改页
 *
 * @author xl
 * @date 2020/9/16 10:10
 */
@Getter
@Accessors(chain = true)
@Builder
@Setter
@ToString
@Schema(description = "线上课程修改页--音视频")
public class GetOnlineStudyVideoForEditView implements Serializable {

    private static final long serialVersionUID = -6668469421044896016L;

    @Schema(description = "线上课程详情")
    private GetOnlineStudyDetailForEditView onlineStudyResp;

    @Schema(description = "正片资源")
    private String positiveMedia;

    @Schema(description = "预告片资源")
    private String trailerMedia;

    @Schema(description = "免费时长")
    private Integer freeTime;

    @Schema(description = "音视频时长")
    private Long mediaTime;

    @Schema(description = "资源类型,父code:1202101271703258888390276")
    private String mediaType;

    @Schema(description = "典默认显示类型，同字典资源类型音频、视频,父code:1202101271703258888390276")
    private String defaultPlay;

    @Schema(description = "字典资源存储类型，链接、videoId,父code:116280460480848888157423")
    private String mediaResourceType;

    @Schema(description = "素材编码")
    private String materialCode;

}
