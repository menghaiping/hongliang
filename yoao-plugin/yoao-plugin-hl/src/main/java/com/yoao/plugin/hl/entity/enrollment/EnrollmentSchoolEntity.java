package com.yoao.plugin.hl.entity.enrollment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 招生院校表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("enrollment_school")
@Schema(description = "招生院校")
public class EnrollmentSchoolEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "院校代码")
    @TableField("school_code")
    private String schoolCode;

    @Schema(description = "院校名称")
    @TableField("school_name")
    private String schoolName;

    @Schema(description = "院校类别：公办/民办")
    @TableField("school_type")
    private String schoolType;

    @Schema(description = "就读地/所在地")
    @TableField("location")
    private String location;

    @Schema(description = "招生网站")
    @TableField("website")
    private String website;

    @Schema(description = "年度（同一院校每年一条快照）")
    @TableField("year")
    private Integer year;

    /**
     * 「同步到该院校全部年度」开关，表里没有这一列。
     * 走 body 而不是 URL query：前端 request 封装对 PUT 统一把参数塞进 body，
     * 拼到 URL 上会跟着参与签名计算，容易踩签名不一致。
     */
    @Schema(description = "是否把院校名称/类别/所在地/网址同步到该院校其他年度快照（仅修改时生效）")
    @TableField(exist = false)
    private Boolean syncAllYears;
}
