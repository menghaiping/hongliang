package com.yoao.plugin.hl.vo.lecturer;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * @Author: yqp
 * @Date: 2020/8/11 16:37
 */
@Data
@Schema(description = "讲师编辑详情-返回体")
public class EditLecturerDetailsResp implements Serializable {
    private static final long serialVersionUID = -4321323156524487525L;

    @Schema(description = "讲师ID")
    private Long id;

    @Schema(description = "讲师code")
    private String code;

    @Schema(description = "讲师姓名")
    private String name;

    @Schema(description = "头像")
    private String headImg;

    @Schema(description = "字典表性别")
    private String sex;

    @Schema(description = "字典表性别名字")
    private String sexName;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "出生日期")
    private LocalDate birthday;

    @Schema(description = "讲师简介")
    private String lecturerIntro;

    @Schema(description = "联系人姓名")
    private String contactName;

    @Schema(description = "联系人手机号")
    private String contactMobile;

    @Schema(description = "字典-讲师状态")
    private String status;

    @Schema(description = "字典-讲师状态")
    private String statusName;

}
