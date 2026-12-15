package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/1/26 11:16
 */
@Schema(description = "智能校验客户答案")
@Data
public class SmartCheckAnswerV2 implements Serializable {
    private static final long serialVersionUID = 7965671844536064586L;
    @Schema(description = "版本编码")
    private String titleVersionsCode;
    @Schema(description = "得分")
    private Integer score;
    @Schema(description = "明细")
    private List<SmartCheckAnswerDtl> smartCheckAnswerDtlList;
}
