package com.yoao.plugin.hl.dto.title.dto;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-22 14:39
 **/
@Schema(description = "手动选题列表返回参数")
@Data
public class HandChoiceTitlePageDTO extends PageRequest {
    private static final long serialVersionUID = -5428130773426501141L;
    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "题干名称")
    private String titleStemName;

    @Schema(description = "题型")
    private String titleType;

    @Schema(description = "版本号")
    private String titleVersionsCode;

    @Schema(description = "标签名称")
    private String tagNames;
}
