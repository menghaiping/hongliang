package com.yoao.plugin.hl.dto.file;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 获取音视频时长请求参数。
 *
 * @author tdd
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "获取音视频时长请求参数")
public class GetVideoTimeReq extends BaseRequest {

    private static final long serialVersionUID = 1L;

    @Schema(description = "音视频地址",required = true)
    private String videoUrl;
}
