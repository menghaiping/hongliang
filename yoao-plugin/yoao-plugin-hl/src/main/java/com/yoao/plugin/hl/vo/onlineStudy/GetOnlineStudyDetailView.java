package com.yoao.plugin.hl.vo.onlineStudy;


import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 获取线上课程详情
 * </p>
 *
 * @author xl
 * @since 2020-09-11
 */
@Getter
@Setter
@ToString
@Tag(name = "课程详情 -基本信息")
public class GetOnlineStudyDetailView extends BaseVO {

    private static final long serialVersionUID = -8485538839811431744L;
    @Schema(description = "编码")
    private String code;

    @Schema(description = "课程名称")
    private String title;

    @Schema(description = "课程简称")
    private String name;

    @Schema(description = "线上课程类型，父：116000632470668888732883")
    private String studyType;

    @Schema(description = "简介")
    private String intro;

    @Schema(description = "课程价格（/100）")
    private Integer unitPrice;

    @Schema(description = "课程图片")
    List<GetOnlineStudyMaterialView> onlineStudyMaterials;

    @Schema(description = "原价划线价（/100）")
    private Integer initialPrice;

    @Schema(description = "字典状态草稿、上架、下架，父code：15973724500420011167510")
    private String status;

    @Schema(description = "课程详情")
    private String studyDetails;

    @Schema(description = "字典上架设置类型 ，父code：116003127956858888155194")
    private String onlineSetType;

    @Schema(description = "定时上架时间")
    private LocalDateTime autoOnlineTime;

    @Schema(description = "字典状态草稿、上架、下架")
    private String statusName;

    @Schema(description = "线上课程类型")
    private String studyTypeName;

    @Schema(description = "主图地址")
    private String mainPicFilePath;

    @Schema(description = "是否支持单独购买，父：1596682955895228010358")
    private String isSingleBuy;

    @Schema(description = "所属类别名称")
    private String categoryName;

    @Schema(description = "音视频类型")
    private String mediaType;

    @Schema(description = "字典图文展示方式")
    private String showAuthType;

    @Schema(description = "字典图文展示方式-名称")
    private String showAuthTypeName;

    @Schema(description = "微信道具id")
    private String productId;

    @Schema(description = "讲师编码")
    private String lecturerCode;

    @Schema(description = "讲师名称")
    private String lecturerName;
}

