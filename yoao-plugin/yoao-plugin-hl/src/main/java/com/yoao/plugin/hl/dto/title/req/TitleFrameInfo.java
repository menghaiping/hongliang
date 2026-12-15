package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-18 16:45
 **/
@Schema(description = "添加试题请求参数")
@Data
public class TitleFrameInfo {
    @Schema(description = "名称")
    private String Name;

    @Schema(description = "素材")
    private List<MaterialInfo> materials;

    @Schema(description = "选项code")
    private String optionCode;

    @Schema(description = "排序")
    private Integer answerSort;

    @Schema(description = "选项排序")
    private String optionSort;

    @Schema(description = "是否是答案")
    private String isAnswer;
}
