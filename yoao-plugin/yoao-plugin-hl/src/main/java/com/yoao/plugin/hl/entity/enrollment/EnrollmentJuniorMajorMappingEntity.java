package com.yoao.plugin.hl.entity.enrollment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 专科→本科专业对照映射表
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("enrollment_junior_major_mapping")
@Schema(description = "专科→本科专业对照映射表")
public class EnrollmentJuniorMajorMappingEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "分组序号")
    @TableField(value = "group_seq")
    private Integer groupSeq;

    @Schema(description = "专科专业代码")
    @TableField(value = "junior_code")
    private String juniorCode;

    @Schema(description = "专科专业名称")
    @TableField(value = "junior_name")
    private String juniorName;

    @Schema(description = "本科专业代码（教育部国标码，如 100501K，跨表关联键）")
    @TableField(value = "major_code")
    private String majorCode;

    @Schema(description = "专升本招考专业代号（如 D3），官方《招生专业与考试科目对照表》第一列，省控线/招生计划用的是这一套码")
    @TableField(value = "enroll_major_code")
    private String enrollMajorCode;

    @Schema(description = "本科专业名称")
    @TableField(value = "major_name")
    private String majorName;

    @Schema(description = "专业基础考试课程代码（01~13，如 10=中医基础）")
    @TableField(value = "exam_subject_code")
    private String examSubjectCode;

    @Schema(description = "考试科目名称")
    @TableField(value = "exam_subject")
    private String examSubject;

    @Schema(description = "考试科目展示串（公共英语 + 专业基础课），仅用于前台展示，不是表字段，避免编辑回写污染 exam_subject")
    @TableField(exist = false)
    private String examSubjectDisplay;

    @Schema(description = "年份")
    @TableField(value = "year")
    private Integer year;
}
