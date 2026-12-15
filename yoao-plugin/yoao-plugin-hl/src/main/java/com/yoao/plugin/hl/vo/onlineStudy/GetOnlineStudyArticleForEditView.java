package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 获取线上课程--图文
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
@Schema(description = "线上课程详情--图文修改页")
public class GetOnlineStudyArticleForEditView implements Serializable {

    private static final long serialVersionUID = -8130512021573903630L;

    @Schema(description = "线上课程详情")
    private GetOnlineStudyDetailForEditView onlineStudyResp;

    @Schema(description = "免费内容")
    private String freeContent;

    @Schema(description = "付费内容")
    private String paidContent;

    @Schema(description = "字典图文展示方式,父code:116287337333538888802973")
    private String showAuthType;

}
