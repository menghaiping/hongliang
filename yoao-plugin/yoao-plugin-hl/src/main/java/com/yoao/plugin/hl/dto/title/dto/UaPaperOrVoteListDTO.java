package com.yoao.plugin.hl.dto.title.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 移动端-试卷/调研问卷列表返回参数
 */
@Schema(description = "移动端-试卷/调研问卷列表返回参数")
@Data
public class UaPaperOrVoteListDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "类型 1-试卷 2-调研问卷")
    private String type;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "版本编码")
    private String versionsCode;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "题目数量")
    private Integer titleNum;

    @Schema(description = "分值（随机抽题时显示 --）")
    private String score;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "修改时间")
    private LocalDateTime gmtModified;

    @Schema(description = "归属分组")
    private String belongGroup;

    @Schema(description = "考试类型")
    private String testType;
}
