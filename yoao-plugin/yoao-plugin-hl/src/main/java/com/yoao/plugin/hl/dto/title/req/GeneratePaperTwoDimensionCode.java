package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-18 10:08
 **/
@Schema(description = "生成试卷二维码")
@Data
public class GeneratePaperTwoDimensionCode extends BaseRequest {
    private static final long serialVersionUID = -688902632839140924L;
    @Schema(description = "试卷url")
    private String url;
    @Schema(description = "二维码宽")
    private Integer width;
    @Schema(description = "二维码高")
    private Integer height;
}
