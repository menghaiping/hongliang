package com.yoao.plugin.customer.vo.customer;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "客户导出视图")
public class CustomerExportView {

    @ExcelProperty("客户ID")
    @Schema(description = "客户编码")
    private String code;

    @ExcelProperty("客户姓名")
    @Schema(description = "客户姓名")
    private String name;

    @ExcelProperty("手机号")
    @Schema(description = "手机号")
    private String phone;

    @ExcelProperty("客户头像")
    @Schema(description = "头像URL")
    private String headImg;

    @ExcelProperty("昵称")
    @Schema(description = "昵称")
    private String nickname;

    @ExcelProperty("注册时间")
    @Schema(description = "创建时间")
    private String createTime;
}
