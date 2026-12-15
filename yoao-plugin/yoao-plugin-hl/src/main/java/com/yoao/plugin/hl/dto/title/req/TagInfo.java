package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-02-26 16:22
 **/
@Schema(description = "标签信息")
@Data
public class TagInfo {
    @Schema(description = "标签编码")
    private String tagCode;
    @Schema(description = "标签名称")
    private String tagName;
}
