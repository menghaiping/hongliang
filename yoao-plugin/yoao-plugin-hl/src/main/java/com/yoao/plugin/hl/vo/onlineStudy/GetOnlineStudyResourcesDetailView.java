package com.yoao.plugin.hl.vo.onlineStudy;


import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <p>
 * 获取线上课程详情-课程资源
 * </p>
 *
 * @author xl
 * @since 2020-09-15
 */
@Getter
@Accessors(chain = true)
@Setter
@ToString
@Tag(name = "课程详情 -课程资源")
public class GetOnlineStudyResourcesDetailView extends BaseVO {

    private static final long serialVersionUID = 4604929090734472980L;

    @Schema(description = "图片资源")
    private List<GetOnlineStudyMaterialView> onlineStudyMaterials;

    @Schema(description = "音视频单课-音视频资源")
    private GetOnlineStudyVideoView onlineStudyVideo;


}
