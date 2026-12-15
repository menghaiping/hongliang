package com.yoao.boot.poster.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @ClassName CreatePosterResp
 * @Author CYS
 * @Date 2026/7/20 13:34
 * @Description
 **/
@Data
@Schema(description = "创建海报响应")
public class CreatePosterResp {

    @Schema(description = "base64")
    public String base64;

    @Schema(description = "文件名称")
    public String fileName;

    public CreatePosterResp() {

    }

    public CreatePosterResp(String base64, String fileName) {
        this.base64 = base64;
        this.fileName = fileName;
    }
}
