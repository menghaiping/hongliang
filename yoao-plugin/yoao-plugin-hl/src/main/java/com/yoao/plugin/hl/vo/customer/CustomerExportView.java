package com.yoao.plugin.hl.vo.customer;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 客户信息导出视图
 *
 * @author cc
 * @date 2026-07-20
 */
@Data
@Schema(description = "客户信息导出")
public class CustomerExportView {

    @Schema(description = "客户编码")
    @ExcelProperty("客户编码")
    private String code;

    @Schema(description = "头像")
    @ExcelProperty("头像")
    private String headImg;

    @Schema(description = "姓名")
    @ExcelProperty("姓名")
    private String name;

    @Schema(description = "手机号")
    @ExcelProperty("手机号")
    private String phone;

    @Schema(description = "所属校区")
    @ExcelProperty("所属校区")
    private String belongCampus;

    @Schema(description = "总课时数")
    @ExcelProperty("总课时数")
    private Long totalClassNum;

    @Schema(description = "剩余课时数")
    @ExcelProperty("剩余课时数")
    private Long remainingClassNum;

    @Schema(description = "是否在读")
    @ExcelProperty("是否在读")
    private String isStudying;

    @Schema(description = "在读阶段")
    @ExcelProperty("在读阶段")
    private String studyPeriod;

    @Schema(description = "归属信息")
    @ExcelProperty("归属信息")
    private String belongInfo;

    @Schema(description = "客户来源")
    @ExcelProperty("客户来源")
    private String sourceTypeName;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private String createTime;

}
