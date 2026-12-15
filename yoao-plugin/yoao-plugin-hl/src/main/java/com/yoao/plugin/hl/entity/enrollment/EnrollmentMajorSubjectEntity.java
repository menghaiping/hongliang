package com.yoao.plugin.hl.entity.enrollment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 本科专业考试科目映射表
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("enrollment_major_subject")
@Schema(description = "本科专业考试科目映射表")
public class EnrollmentMajorSubjectEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "本科专业代号")
    @TableField(value = "major_code")
    private String majorCode;

    @Schema(description = "本科专业名称")
    @TableField(value = "major_name")
    private String majorName;

    @Schema(description = "考试科目代码")
    @TableField(value = "exam_subject_code")
    private String examSubjectCode;

    @Schema(description = "考试科目名称")
    @TableField(value = "exam_subject")
    private String examSubject;

    @Schema(description = "年份")
    @TableField(value = "year")
    private Integer year;
}
