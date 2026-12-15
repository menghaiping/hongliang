package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-22 13:27
 **/
@Schema(description = "指定用户身份信息")
@Data
public class IdentityInfo {
    @Schema(description = "身份编码")
    private String identityCode;
    @Schema(description = "身份名称")
    private String identityName;
    @Schema(description = "问卷版本编码")
    private String voteVersionsCode;
}
