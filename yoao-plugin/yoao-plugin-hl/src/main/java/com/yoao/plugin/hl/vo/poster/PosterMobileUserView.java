package com.yoao.plugin.hl.vo.poster;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @ClassName PosterMobileUserInfo
 * @Author CYS
 * @Date 2026/7/20 8:57
 * @Description
 **/
@Data
@Schema(description = "海报手机用户信息")
public class PosterMobileUserView {

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "头像")
    private String headImg;
}
