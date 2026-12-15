package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 手动操作线上课程权限列表请求
 *
 * @since 2026-10-13
 */
@Getter
@Setter
@ToString
@Tag(name = "手动操作线上课程权限列表")
public class GetCustomerOnlineStudyLogPageReq extends PageRequest {

    private static final long serialVersionUID = 1L;

    @Schema(description = "权限ID")
    private String code;

    @Schema(description = "操作类型（开通权限/关闭权限），不传查全部")
    private String operationType;

    @Schema(description = "客户编号")
    private String equityCustomerCode;

    @Schema(description = "客户姓名（模糊查询）")
    private String customerName;

    @Schema(description = "专栏编码")
    private String onlineStudyCode;

    @Schema(description = "客户手机号")
    private String customerPhone;

    @Schema(description = "专栏名称")
    private String onlineStudyTitle;
}
