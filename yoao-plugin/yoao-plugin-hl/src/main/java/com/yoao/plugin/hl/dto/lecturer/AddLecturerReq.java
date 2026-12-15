package com.yoao.plugin.hl.dto.lecturer;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * <p>
 * 新增讲师信息-请求体
 * </p>
 *
 * @author yqp
 * @since 2020-08-06
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "新增讲师信息-请求体")
public class AddLecturerReq extends BaseRequest {

    @Schema(description = "讲师姓名")
    @NotBlank(message = "讲师姓名不能为空")
    private String name;

    @Schema(description = "讲师名片")
    @NotBlank(message = "讲师名片不能为空")
    private String headImg;

    @Schema(description = "字典表性别")
    @NotBlank(message = "性别不能为空")
    private String sex;

    @Schema(description = "手机号")
    @NotBlank(message = "联系方式不能为空")
    private String mobile;

    @Schema(description = "出生日期")
    @NotNull(message = "出生日期不能为空")
    private Long birthdayTime;

    @Schema(description = "讲师简介")
    private String lecturerIntro;

    @Schema(description = "联系人姓名")
    private String contactName;

    @Schema(description = "联系人手机号")
    private String contactMobile;
}
