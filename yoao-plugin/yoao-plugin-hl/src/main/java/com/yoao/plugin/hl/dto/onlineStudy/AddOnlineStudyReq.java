package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author cc
 * @description:
 * @date 2026/9/16 14:03
 */
@Getter
@Setter
@ToString
@Schema(description = "线上课程详情")
public class AddOnlineStudyReq extends BaseRequest {
    private static final long serialVersionUID = 7955014189432034532L;

    @Schema(description = "课程名称", required = true)
    private String title;

    @Schema(description = "课程简称")
    private String name;

    @Schema(description = "课程简述", required = true)
    private String intro;

    @Schema(description = "课程价格 （*100）", required = true)
    private Integer unitPrice;

    @Schema(description = "原价划线价（*100）")
    private Integer initialPrice;

    @Schema(description = "课程图片")
    private List<AddOnlineStudyMaterialReq> onlineStudyMaterials;

    @Schema(description = "课程详情")
    private String studyDetails;

    @Schema(description = "字典上架设置类型，父：116003127956858888155194", required = true)
    private String onlineSetType;

    @Schema(description = "定时上架时间", hidden = true)
    private LocalDateTime autoOnlineTime;

    @Schema(description = "定时上架时间")
    private Long autoOnlineTimeLong;

    @Schema(description = "字典状态草稿、上架、下架", required = true)
    private String status;

    @Schema(description = "所属类别")
    private String categoryCode;

    @Schema(description = "分享标题")
    private String shareTitle;

    @Schema(description = "分享描述")
    private String shareDescribe;

    @Schema(description = "微信道具id")
    private String productId;

    @Schema(description = "讲师编号")
    private String lecturerCode;

    @Schema(description = "讲师机构编号")
    private String lecturerOrganizationCode;

}
