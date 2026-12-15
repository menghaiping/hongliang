package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-27 18:35
 **/
@Schema(description = "选项")
@Data
public class OptionsInfo {
    @Schema(description = "名称")
    private String name;

    @Schema(description = "素材")
    private List<MaterialInfo> materials;

    @Schema(description = "选项排序")
    private Integer optionSort;

    //（单选、多选、判断）
    @Schema(description = "是否是答案", requiredMode = Schema.RequiredMode.REQUIRED)
    private String isAnswer;

    @Schema(description = "选项code")
    private String optionCode;

    //问卷中的题目选项
    @Schema(description = "关联题目编码，（新建，修改不用传）")
    private String relevanceTitleCode;

    //问卷中的题目选项
    @Schema(description = "是否直接结束")
    private String isEnd;

    //问卷中的题目排序
    @Schema(description = "关联sort")
    private Integer relevanceSort;
}
