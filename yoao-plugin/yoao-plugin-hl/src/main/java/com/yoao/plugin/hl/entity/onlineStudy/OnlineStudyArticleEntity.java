package com.yoao.plugin.hl.entity.onlineStudy;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author cc
 * @description:
 * @date 2026/9/10 16:04
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_online_study_article")
@Tag(name = "OnlineStudyArticleDO对象", description = "线上学习图文")
public class OnlineStudyArticleEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "线上课程编号")
    @TableField(value = "online_study_code")
    private String onlineStudyCode;

    @Schema(description = "免费内容")
    @TableField(value = "free_content", updateStrategy = FieldStrategy.ALWAYS)
    private String freeContent;

    @Schema(description = "付费内容")
    @TableField(value = "paid_content", updateStrategy = FieldStrategy.ALWAYS)
    private String paidContent;

    @Schema(description = "字典图文展示方式")
    @TableField(value = "show_auth_type")
    private String showAuthType;

}
