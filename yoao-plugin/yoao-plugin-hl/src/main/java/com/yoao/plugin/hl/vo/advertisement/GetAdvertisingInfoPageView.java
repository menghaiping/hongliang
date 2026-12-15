package com.yoao.plugin.hl.vo.advertisement;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author admin
 */
@Data
@Schema(description = "广告页抬头列表返回值")
public class GetAdvertisingInfoPageView {
    @Schema(description = "id")
    private Long id;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "广告位置")
    private String location;

    @Schema(description = "上架时间")
    private LocalDateTime startTime;

    @Schema(description = "下架时间")
    private LocalDateTime endTime;

    @Schema(description = "上架时间-时间戳")
    private Long startTimeLong;

    @Schema(description = "下架时间-时间戳")
    private Long endTimeLong;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
