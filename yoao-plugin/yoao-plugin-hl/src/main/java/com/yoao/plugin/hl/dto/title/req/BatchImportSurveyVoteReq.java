package com.yoao.plugin.hl.dto.title.req;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/15 11:29
 */
@Schema(description = "调研问卷批量导入请求参数")
@Data
public class BatchImportSurveyVoteReq extends BaseRequest {

    @ExcelProperty(index = 0)
    @Schema(description = "题目编码")
    private String titleCode;

    @ExcelProperty(index = 1)
    @Schema(description = "题型")
    private String titleTypeName;

    @ExcelProperty(index = 2)
    @Schema(description = "所属页码")
    private String pageNum;

    @ExcelProperty(index = 3)
    @Schema(description = "是否必答")
    private String requiredAnswerName;

    @ExcelProperty(index = 4)
    @Schema(description = "投票题类型")
    private String calculateType;

    @ExcelProperty(index = 5)
    @Schema(description = "投票题每行选项数")
    private String lineOptionsNum;

    @ExcelProperty(index = 6)
    @Schema(description = "投票题至多选")
    private String titleOptionNum;

    @ExcelProperty(index = 7)
    @Schema(description = "问题答题区")
    private String lineText;

    @ExcelProperty(index = 8)
    @Schema(description = "问题提示语")
    private String prompt;

    @ExcelProperty(index = 9)
    @Schema(description = "图片答题")
    private String imageAnswer;

    @ExcelProperty(index = 10)
    @Schema(description = "语音答题")
    private String voiceAnswer;

    @ExcelProperty(index = 11)
    @Schema(description = "附件答题")
    private String attachmentAnswer;

    @ExcelProperty(index = 12)
    @Schema(description = "AI答题")
    private String aiAnswer;
}
