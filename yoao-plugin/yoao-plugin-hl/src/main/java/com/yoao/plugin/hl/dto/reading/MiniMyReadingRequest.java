package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 我的朗读音频-小程序请求参数
 */
@Data
@Schema(description = "我的朗读音频-小程序请求参数")
public class MiniMyReadingRequest extends PageRequest {

    @Schema(description = "客户编码", hidden = true)
    private String customerCode;

    @Schema(description = "状态：待审核、已通过、未通过")
    private String status;

}
