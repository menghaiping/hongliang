package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 手动操作线上课程权限列表返回
 *
 * @since 2026-10-13
 */
@Data
@Tag(name = "手动操作线上课程权限列表")
public class GetCustomerOnlineStudyLogPageDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "权限ID")
    private String code;

    @Schema(description = "客户姓名")
    private String customerName;

    @Schema(description = "客户手机号")
    private String customerPhone;

    @Schema(description = "专栏名称")
    private String onlineStudyTitle;

    @Schema(description = "专栏编码")
    private String onlineStudyCode;

    @Schema(description = "操作类型")
    private String operationType;

    @Schema(description = "操作类型名称")
    private String operationTypeName;

    @Schema(description = "操作时间")
    private LocalDateTime createTime;

    @Schema(description = "操作人ID")
    private Long createBy;

    @Schema(description = "操作人")
    private String operatorName;

    @Schema(description = "备注说明")
    private String remark;
}
