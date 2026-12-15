package com.yoao.plugin.hl.vo.onlineStudy;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

/**
 * 手动操作线上课程权限列表导出
 *
 * @since 2026-10-13
 */
@Data
@Tag(name = "导出线上课程权限操作日志")
public class ExportCustomerOnlineStudyLogResp implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "权限ID")
    @ExcelProperty("权限ID")
    private String code;

    @Schema(description = "客户姓名")
    @ExcelProperty("客户姓名")
    private String customerName;

    @Schema(description = "客户手机号")
    @ExcelProperty("客户手机号")
    private String customerPhone;

    @Schema(description = "专栏名称")
    @ExcelProperty("专栏名称")
    private String onlineStudyTitle;

    @Schema(description = "专栏编码")
    @ExcelProperty("专栏编码")
    private String onlineStudyCode;

    @Schema(description = "类型")
    @ExcelProperty("类型")
    private String operationTypeName;

    @Schema(description = "操作时间")
    @ExcelProperty("操作时间")
    private String createTime;

    @Schema(description = "操作人")
    @ExcelProperty("操作人")
    private String operatorName;

    @Schema(description = "备注说明")
    @ExcelProperty("备注说明")
    private String remark;
}
