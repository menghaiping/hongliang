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
 * 线上课程收藏
 * </p>
 *
 * @since 2026-10-14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_online_study_collect")
@Tag(name = "OnlineStudyCollectDO对象", description = "线上课程收藏")
public class OnlineStudyCollectEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "线上课程编码")
    @TableField(value = "online_study_code")
    private String onlineStudyCode;

    @Schema(description = "客户用户ID")
    @TableField(value = "customer_user_id")
    private Long customerUserId;

    @Schema(description = "客户编号")
    @TableField(value = "customer_code")
    private String customerCode;

    @Schema(description = "状态")
    @TableField(value = "status")
    private String status;

}
