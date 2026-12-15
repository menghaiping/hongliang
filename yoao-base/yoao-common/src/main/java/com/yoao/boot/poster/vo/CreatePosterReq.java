package com.yoao.boot.poster.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @ClassName CreatePosterReq
 * @Author CYS
 * @Date 2026/7/20 12:43
 * @Description
 **/
@Data
@Schema(description = "创建海报请求")
public class CreatePosterReq {

    @Schema(description = "宽度")
    public Integer width;

    @Schema(description = "高度")
    public Integer height;

    @Schema(description = "海报参数数据")
    public List<CreatePosterDataReq> data;

    public CreatePosterReq() {

    }

    public CreatePosterReq(Integer width, Integer height, List<CreatePosterDataReq> data) {
        this.width = width;
        this.height = height;
        this.data = data;
    }
}
