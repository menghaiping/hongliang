package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @description: 编辑线上课程权限操作日志备注
 * @since 2026-10-13
 */
@Getter
@Setter
@ToString
@Tag(name = "编辑线上课程权限操作日志备注")
public class UpdateCustomerOnlineStudyLogRemarkReq extends BaseRequest {

    private static final long serialVersionUID = 1L;

    @Schema(description = "操作日志ID", required = true)
    private String code;

    @Schema(description = "备注说明")
    private String remark;
}
