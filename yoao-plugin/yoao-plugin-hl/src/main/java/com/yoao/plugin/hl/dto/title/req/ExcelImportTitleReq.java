package com.yoao.plugin.hl.dto.title.req;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/6/11 13:22
 */
@Data
@Schema(description = "导入题目请求参数")
public class ExcelImportTitleReq extends BaseRequest {
    @Schema(description = "题目编码", required = true)
    @ExcelProperty(value = "题目编码（必填）")
    private String titleCode;

    @Schema(description = "分值", required = true)
    @ExcelProperty(value = "分值（必填）")
    private Double score;
}
