package com.yoao.plugin.hl.dto.advertisement;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
/**
 * @author admin
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "修改广告页抬头明细入参")
public class UpdateAdvertisingDtlRequest extends BaseRequest {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "广告明细标题")
    private String title;

    @Schema(description = "广告业抬头code", hidden = true)
    private String advertisingCode;

    @Schema(description = "链接地址方式")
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

    @Schema(description = "是否删除，删除数据该字段设置为 1")
    private Integer isDelete;

    @Schema(description = "排序权重")
    private Integer priority;
}
