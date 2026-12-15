package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 获得线上课程--专栏修改页
 * </p>
 *
 * @author xl
 * @since 2020-09-11
 */
@Getter
@Accessors(chain = true)
@Builder
@Setter
@ToString
@Schema(description = "线上课程详情--专栏修改页")
public class GetOnlineStudyColumnForEditView implements Serializable {

    private static final long serialVersionUID = -1622870587755153335L;
    @Schema(description = "线上课程详情")
    private GetOnlineStudyDetailForEditView onlineStudyResp;

    @Schema(description = "介绍视频")
    private String introMedia;

    @Schema(description = "介绍视频时长(秒)")
    private Long introMediaTime;

//    @Schema(description = "是否支持单独购买，父：1596682955895228010358")
//    private String isSingleBuy;
//
//    @Schema(description = "字典免费章节类型，随机、前几章，父：116034379427248888453777")
//    private String freeType;
//
//    @Schema(description = "免费章节数")
//    private Integer freeValue;

    @Schema(description = "关联线上课程")
    private List<GetOnlineStudySelectView> onlineStudyColumnDtls;

    @Schema(description = "是否显示展示子集编码")
    private String isShowSub;

}
