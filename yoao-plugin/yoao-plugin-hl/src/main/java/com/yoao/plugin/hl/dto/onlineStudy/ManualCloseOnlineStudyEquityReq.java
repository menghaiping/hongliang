package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @description: 手动关闭线上课程权限
 * @since 2026-10-12
 */
@Getter
@Setter
@ToString
@Tag(name = "手动关闭线上课程权限")
public class ManualCloseOnlineStudyEquityReq extends BaseRequest {

    private static final long serialVersionUID = 1L;

    @Schema(description = "权益人客户编号", required = true)
    private String equityCustomerCode;

    @Schema(description = "线上学习编号", required = true)
    private String onlineStudyCode;

    @Schema(description = "备注")
    private String remark;
}
