package com.yoao.plugin.hl.vo.advertisement;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @ClassName MiniGetAdvertisingInfoResp
 * @Author CYS
 * @Date 2026/7/20 19:13
 * @Description
 **/
@Data
@Schema(description = "小程序-查询广告页抬头返回值")
public class MiniGetAdvertisingInfoView {

    @Schema(description = "编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "广告位置")
    private String location;

    @Schema(description = "广告明细")
    private List<MiniGetAdvertisingDtlView> advertisingDtlList;
}
