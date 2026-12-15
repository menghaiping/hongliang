package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 *
 * </p>
 *
 * @author tdd
 * @since 2024-01-24
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_vote_versions")

public class VoteVersionsDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "版本号")
    @TableField(value = "code")
    private String code;

    @Schema(description = "问卷名称")
    @TableField(value = "vote_name")
    private String voteName;

    @Schema(description = "问卷编码")
    @TableField(value = "vote_code")
    private String voteCode;

    @Schema(description = "状态")
    @TableField(value = "status")
    private String status;

    @Schema(description = "是否支持重新投票")
    @TableField(value = "is_again_vote")
    private String isAgainVote;

    @Schema(description = "题目显示（分不分页）")
    @TableField(value = "title_show")
    private String titleShow;

    @Schema(description = "投票结果")
    @TableField(value = "vote_result")
    private String voteResult;

    @Schema(description = "是否配置答题起止时间")
    @TableField(value = "is_configuration_time")
    private String isConfigurationTime;

    @Schema(description = "起始时间")
    @TableField(value = "starting_time")
    private LocalDateTime startingTime;

    @Schema(description = "截止时间")
    @TableField(value = "deadline")
    private LocalDateTime deadline;

    @Schema(description = "是否配置用户身份")
    @TableField(value = "is_configuration_user_identity")
    private String isConfigurationUserIdentity;

    @Schema(description = "海报配图")
    @TableField(value = "poster_url")
    private String posterUrl;

    @Schema(description = "是否跳转")
    @TableField(value = "is_skip")
    private String isSkip;
}
