package com.yoao.plugin.hl.vo.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yoao.plugin.hl.dto.title.req.MaterialInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/21 9:34
 */
@Data
@Schema(description = "调研问卷选项")
public class SurveyVoteOptionResp {
    @Schema(description = "选项编码")
    private String optionCode;
    @TableField(value = "选项名称")
    private String optionName;
    @Schema(description = "选项排序")
    private Integer optionSort;
    @Schema(description = "分值")
    private Integer score;
    @Schema(description = "是否填空")
    private String isFill;
    @Schema(description = "客户是否选中")
    private String isChecked;
    @Schema(description = "客户填写内容")
    private String fillContent;
    @Schema(description = "素材")
    private List<MaterialInfo> materials;
}
