package com.yoao.plugin.hl.entity.onlineStudy;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 线上学习
 * </p>
 *
 * @author myk
 * @since 2020-09-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_online_study")
@Tag(name = "OnlineStudyDO对象", description = "线上学习")
public class OnlineStudyEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "课程标题")
    @TableField(value = "title")
    private String title;

    @Schema(description = "课程简称")
    @TableField(value = "name", updateStrategy = FieldStrategy.ALWAYS)
    private String name;

    @Schema(description = "字典状态草稿、上架、下架")
    @TableField(value = "status")
    private String status;

    @Schema(description = "单音视频、图文、专栏")
    @TableField(value = "study_type")
    private String studyType;

    @Schema(description = "课程价格")
    @TableField(value = "unit_price")
    private Integer unitPrice;

    @Schema(description = "原价划线价")
    @TableField(value = "initial_price")
    private Integer initialPrice;

    @Schema(description = "简介")
    @TableField(value = "intro", updateStrategy = FieldStrategy.ALWAYS)
    private String intro;

    @Schema(description = "课程详情")
    @TableField(value = "study_details", updateStrategy = FieldStrategy.ALWAYS)
    private String studyDetails;

    @Schema(description = "上架时间")
    @TableField(value = "online_time")
    private LocalDateTime onlineTime;

    @Schema(description = "所属类别")
    @TableField(value = "category_code")
    private String categoryCode;

    @Schema(description = "字典上架设置类型")
    @TableField(value = "online_set_type")
    private String onlineSetType;

    @Schema(description = "定时上架时间")
    @TableField(value = "auto_online_time")
    private LocalDateTime autoOnlineTime;

    @Schema(description = "分享标题")
    @TableField(value = "share_title")
    private String shareTitle;

    @Schema(description = "分享描述")
    @TableField(value = "share_describe")
    private String shareDescribe;

    @Schema(description = "主图")
    @TableField(value = "img_main")
    private String imgMain;

    @Schema(description = "是否支持单独购买")
    @TableField(value = "is_single_buy")
    private String isSingleBuy;

    @Schema(description = "第一次上架时间")
    @TableField(value = "first_online_time")
    private LocalDateTime firstOnlineTime;

    @Schema(description = "微信道具id")
    @TableField(value = "product_id")
    private String productId;

    @Schema(description = "讲师编号")
    @TableField(value = "lecturer_code")
    private String lecturerCode;

    @Schema(description = "讲师机构编号")
    @TableField(value = "lecturer_organization_code")
    private String lecturerOrganizationCode;
}
