package com.yoao.plugin.hl.dto.file;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 获取视频封面图片请求参数（兼容 zhenghe-bmp 的 GetFirstVideoImgReq）。
 *
 * @author tdd
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "获取视频封面图片请求参数")
public class GetFirstVideoImgReq extends BaseRequest {

    private static final long serialVersionUID = 1L;

    @Schema(description = "视频地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private String videoUrl;

    @Schema(description = "截图开始时间（单位：秒）")
    private Long screenShotStartDateLong;

    @Schema(description = "截图结束时间（单位：秒）")
    private Long screenShotEndDateLong;

    @Schema(description = "是否需要logo（当前逻辑已不再根据此字段加水印，仅保留兼容）")
    private String isAddLogo;
}
