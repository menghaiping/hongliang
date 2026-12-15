package com.yoao.plugin.hl.vo.title;

import com.yoao.plugin.hl.dto.title.req.MaterialInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-25 13:17
 **/
@Schema(description = "题目统计返回参数")
@Data
public class OptionInfo {
    @Schema(description = "选择率")
    private Integer selectivity ;

    @Schema(description = "选择人数")
    private Integer num;

    @Schema(description = "选项")
    private String option;

    @Schema(description = "是否是正确答案")
    private String isAnswer;

    @Schema(description = "选项素材")
    private List<MaterialInfo> optionMaterial;

}
