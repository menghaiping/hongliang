package com.yoao.plugin.hl.entity.lecturer;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * <p>
 * 讲师基础信息表
 * </p>
 *
 * @author yqp
 * @since 2021-07-13
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_lecturer")
@Tag(name = "LecturerDO对象", description = "讲师基础信息表")
public class LecturerDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "编号")
    @TableField(value = "code")
    private String code;

    @Schema(description = "讲师姓名")
    @TableField(value = "name")
    private String name;

    @Schema(description = "字典表性别")
    @TableField(value = "sex")
    private String sex;

    @Schema(description = "出生日期")
    @TableField(value = "birthday")
    private LocalDate birthday;

    @Schema(description = "讲师名片")
    @TableField(value = "head_img")
    private String headImg;

    @Schema(description = "手机号")
    @TableField(value = "mobile")
    private String mobile;

    @Schema(description = "联系人姓名")
    @TableField(value = "contact_name")
    private String contactName;

    @Schema(description = "联系人手机号")
    @TableField(value = "contact_mobile")
    private String contactMobile;

    @Schema(description = "讲师简介")
    @TableField(value = "lecturer_intro")
    private String lecturerIntro;

    @Schema(description = "字典表状态待生效、生效")
    @TableField(value = "status")
    private String status;
}
