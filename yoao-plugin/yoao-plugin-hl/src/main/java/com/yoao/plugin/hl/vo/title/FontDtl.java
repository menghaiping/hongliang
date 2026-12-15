package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/17 15:11
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-04-17 15:11
 **/
@Data
public class FontDtl {
    @Schema(description = "字体颜色")
    private String fontColor;
    @Schema(description = "字体大小")
    private String fontSize;
    @Schema(description = "字体格式")
    private String fontName;
    @Schema(description = "字体顺序")
    private Integer index;
    @Schema(description = "是否加粗")
    private String isBold;
    @Schema(description = "是否倾斜")
    private String isItalic;
    @Schema(description = "是否有下划线")
    private String isUnderline;
    @Schema(description = "字")
    private String font;
}
