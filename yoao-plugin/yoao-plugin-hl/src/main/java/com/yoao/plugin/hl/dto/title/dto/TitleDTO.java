package com.yoao.plugin.hl.dto.title.dto;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.yoao.boot.common.PageRequest;
 
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-19 10:06
 **/
@Schema(description = "题目列表返回参数")
@Data
public class TitleDTO extends PageRequest {
    private static final long serialVersionUID = 5166952107834796902L;
    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "题干名称")
    private String titleStemName;

    @Schema(description = "题型")
    private String titleType;

    @Schema(description = "调用次数")
    private Long callTimes;

    @Schema(description = "正确率")
    private Integer accuracy;

    @Schema(description = "创建时间")
    @DateTimeFormat
    private LocalDateTime gmtCreate;

    @Schema(description = "修改时间")
    @DateTimeFormat
    private LocalDateTime gmtModified;

    @Schema(description = "版本号")
    private String titleVersionsCode;

    @Schema(description = "答题人次")
    private Integer answerTime;

    @Schema(description = "标签名称")
    private String tagNames;

    @Schema(description = "填空题类型,父：117540117440718888379703")
    private String fillTitleType;

    @Schema(description = "创建人编码")
    private Long createBy;

    @Schema(description = "修改人编码")
    private Long updateBy;

    @Schema(description = "归属分组")
    private String belongGroup;
}
