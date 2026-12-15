package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;

/**
 * <p>
 * 移动端-单课播放信息请求参数
 * </p>
 *
 * @since 2026-10-14
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@Tag(name = "移动端-单课播放信息请求参数")
public class GetOnlineStudyPlayInfoReq extends BaseRequest {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "单课编码不能为空")
    @Schema(description = "单课编码", required = true)
    private String onlineStudyCode;

    @Schema(description = "客户编码", hidden = true)
    private String customerCode;

}
