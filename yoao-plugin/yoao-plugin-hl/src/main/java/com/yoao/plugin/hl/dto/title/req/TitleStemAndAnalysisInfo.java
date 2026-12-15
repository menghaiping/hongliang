package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-27 18:30
 **/
@Schema(description = "题干和解析")
@Data
public class TitleStemAndAnalysisInfo {
    @Schema(description = "名称")
    private String name;

    @Schema(description = "素材")
    private List<MaterialInfo> materials;

    @Schema(description = "请求无需传")
    private String exchangeCode;

}
