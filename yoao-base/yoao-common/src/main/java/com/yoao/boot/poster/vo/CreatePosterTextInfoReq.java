package com.yoao.boot.poster.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.awt.*;

/**
 * @ClassName CreatePosterTextInfoReq
 * @Author CYS
 * @Date 2026/7/24 17:26
 * @Description
 **/
@Data
@Schema(description = "海报字体配置")
public class CreatePosterTextInfoReq {

    @Schema(description = "字体类型")
    private String fontType;

    @Schema(description = "字体颜色")
    private String fontColor;

    @Schema(description = "字体大小")
    private Integer fontSize;


    public CreatePosterTextInfoReq() {

    }

    public CreatePosterTextInfoReq(String fontType, String fontColor, Integer fontSize) {
        this.fontType = fontType;
        this.fontColor = fontColor;
        this.fontSize = fontSize;
    }
}
