package com.yoao.plugin.hl.dto.advertisement;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
/**
 * @author admin
 */
@Data
@Schema(description = "新增广告页抬头入参")
public class AddAdvertisingDtlRequest {

    @Schema(description = "编码", hidden = true)
    private String code;

    @Schema(description = "广告明细标题")
    private String title;

    @Schema(description = "广告业抬头code", hidden = true)
    private String advertisingCode;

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

    @Schema(description = "排序权重")
    @TableField(value = "priority")
    private Integer priority;


}
