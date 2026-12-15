package com.yoao.plugin.hl.vo.advertisement;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
/**
 * @author admin
 */
@Data
@Schema(description = "广告位详情返回值")
public class GetAdvertisingInfoDetailView {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "广告位置")
    private String location;

    @Schema(description = "上架时间")
    private Long startTimeLong;

    @Schema(description = "下架时间")
    private Long endTimeLong;

    @Schema(description = "上架时间")
    private LocalDateTime startTime;

    @Schema(description = "下架时间")
    private LocalDateTime endTime;

    @Schema(description = "广告明细")
    private List<GetAdvertisingDtlView> advertisingDtlList;

}
