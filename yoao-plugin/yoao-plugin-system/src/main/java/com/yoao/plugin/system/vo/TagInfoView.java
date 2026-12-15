package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "标签信息")
public class TagInfoView {

    @Schema(description = "编码")
    private String tagCode;

    @Schema(description = "标签值")
    private String tagValue;

    @Schema(description = "标签统计")
    private Long tagCnt;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "状态-字典值")
    private String status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "标签颜色（十六进制色值）")
    private String tagColor;
}
