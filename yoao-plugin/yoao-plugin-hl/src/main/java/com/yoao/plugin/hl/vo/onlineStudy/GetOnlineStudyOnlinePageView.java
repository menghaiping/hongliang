package com.yoao.plugin.hl.vo.onlineStudy;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * <p>
 * 获取线上课程列表
 * </p>
 *
 * @author xl
 * @since 2020-09-11
 */
@Getter
@Setter
@ToString
@Tag(name = "获取线上课程列表")
public class GetOnlineStudyOnlinePageView {

    private static final long serialVersionUID = -3679553713918368067L;

    @Schema(description = "课程编码")
    @TableField(value = "tos.code")
    private String code;

    @Schema(description = "id")
    @TableField(value = "tos.id")
    private Long id;

    @Schema(description = "课程名称")
    @TableField(value = "tos.title")
    private String title;

    @Schema(description = "课程价格（/100）")
    @TableField(value = "tos.unit_price")
    private Integer unitPrice;

    @Schema(description = "课程类型，父：116000632470668888732883")
    @TableField(value = "tos.study_type")
    private String studyType;

    @Schema(description = "字典状态草稿、上架、下架，父code：15973724500420011167510")
    @TableField(value = "tos.status")
    private String status;

    @Schema(description = "创建时间")
    @TableField(value = "tos.gmt_create")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(value = "tos.gmt_modified")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "主图")
    private String imgMain;

    @Schema(description = "所属类别Code")
    private String categoryCode;

    @Schema(description = "所属类别名称")
    private String categoryName;

    @Schema(description = "资源类型")
    private String mediaType;

    @Schema(description = "归属专栏名称")
    private String belongColumnName;

    @Schema(description = "子集数")
    private Integer subNum;

    @Schema(description = "音视频时长")
    private Long mediaTime;

    @Schema(description = "讲师名称")
    private String lecturerName;

    @Schema(description = "是否前置")
    private String isPreposition;

    @Schema(description = "前置排序")
    private Integer prepositionSort;

}
