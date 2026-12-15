package com.yoao.plugin.hl.entity.onlineStudy;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 线上学习专栏
 * </p>
 *
 * @author myk
 * @since 2020-09-14
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_online_study_column")
@Tag(name = "OnlineStudyColumnDO对象", description = "线上学习专栏")
public class OnlineStudyColumnEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "线上课程编号")
    @TableField(value = "online_study_code")
    private String onlineStudyCode;

    @Schema(description = "总集数")
    @TableField(value = "total_chapter_num")
    private Integer totalChapterNum;

    @Schema(description = "更新集数")
    @TableField(value = "publish_chapter_num")
    private Integer publishChapterNum;

    @Schema(description = "是否前置")
    @TableField(value = "is_preposition")
    private String isPreposition;

    @Schema(description = "前置排序")
    @TableField(value = "preposition_sort")
    private Integer prepositionSort;

}
