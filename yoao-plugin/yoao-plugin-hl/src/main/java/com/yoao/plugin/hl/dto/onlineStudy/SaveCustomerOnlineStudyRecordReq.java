package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 保存客户学习记录（专栏 / 单课 / 图文通用）
 * </p>
 *
 * @since 2026-10-13
 */
@Data
@Schema(description = "保存客户学习记录")
public class SaveCustomerOnlineStudyRecordReq extends BaseRequest {

    private static final long serialVersionUID = 1L;
    @Schema(description = "音视频父编号，如专栏")
    private String parentStudyCode;

    @Schema(description = "在线学习编号", required = true)
    private String onlineStudyCode;

    @Schema(description = "学习类型，父字典：116000632470668888732883", required  = true)
    private String onlineStudyType;

    @Schema(description = "音视频序号；专栏音视频序号，表示学习到哪个单课")
    private String onlineStudySeq;

    @Schema(description = "学习时长")
    private Long learnDurationTime;

    @Schema(description = "客户编号", hidden = true)
    private String customerCode;

    @Schema(description = "客户用户ID", hidden = true)
    private Long customerUserId;

}
