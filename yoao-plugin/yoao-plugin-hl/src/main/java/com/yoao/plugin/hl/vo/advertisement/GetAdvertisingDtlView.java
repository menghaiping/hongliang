package com.yoao.plugin.hl.vo.advertisement;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
/**
 * @author admin
 */
@Data
@Schema(description = "广告明细")
public class GetAdvertisingDtlView {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "广告明细抬头")
    private String title;

    @Schema(description = "广告业抬头code")
    private String advertisingCode;

    @Schema(description = "链接方式：外部/内部")
    private String linkType;

    @Schema(description = "链接地址")
    private String linkUrl;

    @Schema(description = "链接名称")
    private String linkName;

    @Schema(description = "背景图片/视频")
    private String advertisingImg;

    @Schema(description = "视频")
    private String advertisingVideo;

    @Schema(description = "上架时间")
    private Long startTimeLong;

    @Schema(description = "下架时间")
    private Long endTimeLong;

    @Schema(description = "上架时间", hidden = true)
    private LocalDateTime startTime;

    @Schema(description = "下架时间", hidden = true)
    private LocalDateTime endTime;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    @Schema(description = "排序权重")
    private Integer priority;

    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;
}
