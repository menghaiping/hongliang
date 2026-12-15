package com.yoao.plugin.hl.dto.lecturer;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;



@Data
@Schema(description = "更新讲师-请求体")
public class EditLecturerReq extends BaseRequest {

    private static final long serialVersionUID = 385527884142735853L;

    @Schema(description = "讲师ID", required = true)
    @NotNull(message = "讲师ID不能为空")
    private Long id;

    @Schema(description = "讲师姓名", required = true)
    @NotBlank(message = "讲师姓名不能为空")
    private String name;

    @Schema(description = "头像", required = true)
    @NotBlank(message = "头像不能为空")
    private String headImg;

    @Schema(description = "字典表性别", required = true)
    @NotBlank(message = "性别不能为空")
    private String sex;

    @Schema(description = "手机号", required = true)
    @NotBlank(message = "手机号不能为空")
    private String mobile;

    @Schema(description = "出生日期", required = true)
    @NotNull(message = "出生日期不能为空")
    private Long birthdayTime;

    @Schema(description = "讲师简介")
    private String lecturerIntro;

    @Schema(description = "联系人姓名")
    private String contactName;

    @Schema(description = "联系人手机号")
    private String contactMobile;


}
