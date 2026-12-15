package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-06-03 09:42
 **/
@Schema(description = "添加试题请求参数")
@Data
public class AddTitleOptionsInfo {
    @Schema(description = "名称")
    private String name;

    @Schema(description = "素材")
    private List<MaterialInfo> materials;

    @Schema(description = "选项排序")
    private Integer optionSort;

    //（单选、多选、判断）
    @Schema(description = "是否是答案")
    private String isAnswer;

    @Schema(description = "选项code")
    private String optionCode;
}
