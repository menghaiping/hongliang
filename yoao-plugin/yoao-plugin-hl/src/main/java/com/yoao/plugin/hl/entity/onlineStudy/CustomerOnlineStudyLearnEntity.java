package com.yoao.plugin.hl.entity.onlineStudy;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 客户线上学习记录
 * </p>
 *
 * @since 2026-10-13
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_customer_online_study_learn")
@Tag(name = "CustomerOnlineStudyLearnDO对象", description = "客户线上学习记录")
public class CustomerOnlineStudyLearnEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "音视频父编号，如专栏")
    @TableField(value = "parent_study_code")
    private String parentStudyCode;

    @Schema(description = "字典学习类型，音视频、专栏、专栏音视频、图文")
    @TableField(value = "online_study_type")
    private String onlineStudyType;

    @Schema(description = "在线学习编号")
    @TableField(value = "online_study_code")
    private String onlineStudyCode;

    @Schema(description = "音视频序号；专栏音视频序号，表示学习到哪个单课")
    @TableField(value = "online_study_seq")
    private String onlineStudySeq;

    @Schema(description = "学习时长")
    @TableField(value = "learn_duration_time")
    private Long learnDurationTime;

    @Schema(description = "学习完成次数，0未完成，1已完成")
    @TableField(value = "learn_complete_cnt")
    private Integer learnCompleteCnt;

    @Schema(description = "客户用户ID")
    @TableField(value = "customer_user_id")
    private Long customerUserId;

    @Schema(description = "客户编号")
    @TableField(value = "customer_code")
    private String customerCode;

    @Schema(description = "查看次数")
    @TableField(value = "check_num")
    private Integer checkNum;

}
