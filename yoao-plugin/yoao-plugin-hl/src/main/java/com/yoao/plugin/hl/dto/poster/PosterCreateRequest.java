package com.yoao.plugin.hl.dto.poster;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;

/**
 * @ClassName PosterCreateRequest
 * @Author CYS
 * @Date 2026/7/17 19:36
 * @Description
 **/

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "海报创建请求")
public class PosterCreateRequest extends BaseRequest {

    @NotBlank(message = "海报来源类型不能为空")
    @Schema(description = "海报来源类型")
    private String sourceType;

    @NotBlank(message = "海报二维码Url不能为空")
    @Schema(description = "海报二维码Url")
    private String url;

    @Schema(description = "产品code",example = "产品code")
    private String productCode;
}
