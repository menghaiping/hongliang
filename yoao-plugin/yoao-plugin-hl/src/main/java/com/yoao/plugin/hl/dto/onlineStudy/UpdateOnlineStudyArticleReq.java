package com.yoao.plugin.hl.dto.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author cc
 * @description:
 * @date 2026/9/16 14:23
 */
@Getter
@Setter
@ToString
@Schema(description = "线上课程详情--图文")
public class UpdateOnlineStudyArticleReq extends UpdateOnlineStudyReq {

    private static final long serialVersionUID = 8493584606349917036L;

    @Schema(description = "免费内容")
    private String freeContent;

    @Schema(description = "付费内容")
    private String paidContent;

    @Schema(description = "字典图文展示方式,父code:116287337333538888802973", required = true)
    private String showAuthType;
}
