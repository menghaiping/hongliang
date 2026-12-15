package com.yoao.plugin.system.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "User export view")
public class UserExportView {

    @ExcelProperty("用户ID")
    @Schema(description = "用户ID")
    private String code;

    @ExcelProperty("头像")
    @Schema(description = "头像URL")
    private String avatar;

    @ExcelProperty("账号")
    @Schema(description = "账号")
    private String account;

    @ExcelProperty("姓名")
    @Schema(description = "姓名")
    private String username;

    @ExcelProperty("手机号")
    @Schema(description = "手机号")
    private String phone;

    @ExcelProperty("状态")
    @Schema(description = "状态：1启用，0停用")
    private String status;

    @ExcelProperty("创建时间")
    @Schema(description = "创建时间")
    private String createTime;
}
