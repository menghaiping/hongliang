package com.yoao.plugin.hl.vo.advertisement;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @ClassName MiniGetAdvertisingDtlResp
 * @Author CYS
 * @Date 2026/7/20 19:14
 * @Description
 **/
@Data
@Schema(description = "小程序-广告明细")
public class MiniGetAdvertisingDtlView {

    @Schema(description = "链接地址")
    private String linkUrl;

    @Schema(description = "背景图片/视频")
    private String advertisingImg;

    @Schema(description = "视频")
    private String advertisingVideo;
}
