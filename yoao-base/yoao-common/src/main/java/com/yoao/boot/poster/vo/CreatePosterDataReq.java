package com.yoao.boot.poster.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.awt.*;

/**
 * @ClassName CreatePosterDataReq
 * @Author CYS
 * @Date 2026/7/20 13:21
 * @Description
 **/
@Data
@Schema(description = "创建海报参数请求")
public class CreatePosterDataReq {

    @Schema(description = "参数类型")
    public String type;

    @Schema(description = "参数内容")
    public String content;

    @Schema(description = "x坐标")
    public Integer x;

    @Schema(description = "y坐标")
    public Integer y;

    @Schema(description = "宽度")
    public Integer width;

    @Schema(description = "高度")
    public Integer height;

    @Schema(description = "字体信息")
    private CreatePosterTextInfoReq textInfo;

    @Schema(description = "圆角半径（仅圆角图片类型使用）")
    private Integer radius;

    @Schema(description = "边框宽度，0 表示无边框（仅圆角图片类型使用）")
    private Integer border;

    @Schema(description = "内边距（仅圆角图片类型使用）")
    private Integer padding;


    public CreatePosterDataReq() {

    }

    public CreatePosterDataReq(String type,
                               String content,
                               Integer x,
                               Integer y,
                               Integer width,
                               Integer height,
                               CreatePosterTextInfoReq textInfo

    ) {
        this.type = type;
        this.content = content;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.textInfo = textInfo;
    }


}
