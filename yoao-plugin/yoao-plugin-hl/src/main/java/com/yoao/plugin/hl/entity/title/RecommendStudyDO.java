package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 推荐学习
 * </p>
 *
 * @author tdd
 * @since 2024-12-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_recommend_study")
@Schema(description = "推荐学习")
public class RecommendStudyDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "试卷编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "试卷编码")
    @TableField(value = "paper_code")
    private String paperCode;

    @Schema(description = "试卷版本号")
    @TableField(value = "paper_versions_code")
    private String paperVersionsCode;

    @Schema(description = "推荐类型")
    @TableField(value = "recommend_type")
    private String recommendType;

    @Schema(description = "推荐编码")
    @TableField(value = "recommend_code")
    private String recommendCode;

    @Schema(description = "推荐子类型")
    @TableField(value = "recommend_sub_type")
    private String recommendSubType;

    @Schema(description = "推荐编码")
    @TableField(value = "recommend_name")
    private String recommendName;

    @Schema(description = "排序")
    @TableField(value = "sort")
    private Integer sort;

    @Schema(description = "主图")
    @TableField(value = "img_main")
    private String imgMain;

    @Schema(description = "位置：题目、试卷")
    @TableField(value = "site")
    private String site;

    @Schema(description = "方式：手动、智能")
    @TableField(value = "way")
    private String way;
}
