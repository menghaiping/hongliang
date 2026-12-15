package com.yoao.plugin.customer.dto.mobile;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "微信小程序静默登录请求")
public class WechatSilentLoginRequest extends BaseRequest {

    @NotBlank
    @Schema(description = "wx.login 返回的 code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "昵称", example = "微信用户")
    private String nickname;

    @Schema(description = "头像地址")
    private String avatarUrl;

    @Schema(description = "微信号")
    private String wechatNo;

    @Schema(description = "来源", example = "miniapp")
    private String source;

    @Schema(description = "分享客户ID")
    private String shareCustomerUserId;

    @Schema(description = "来源大类（流量入口）：poster、link、moment")
    private String registerSourceCategory;

    @Schema(description = "来源中类（内容形态）：product、card、courseware、audio")
    private String registerSourceType;

    @Schema(description = "来源小类（具体ID）：课程code、课件code等")
    private String registerSourceDetail;
}