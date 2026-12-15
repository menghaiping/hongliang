package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
@Schema(description = "标签分页视图")
public class TagPageView {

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

    @Schema(description = "归属类目")
    private String belongCategory;

    @Schema(description = "标签归属类型")
    private String tagSysType;

    @Schema(description = "标签动静类型")
    private String tagModeType;

    @Schema(description = "创建时间")
    @DateTimeFormat
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @DateTimeFormat
    private LocalDateTime updateTime;

    @Schema(description = "标签颜色（十六进制色值）")
    private String tagColor;
}
