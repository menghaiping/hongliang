package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/8/2 16:07
 */

import com.alibaba.excel.annotation.ExcelProperty;
import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-08-02 16:07
 **/
@Schema(description = "批量导入新增交换填空题目请求出参数")
@Data
public class BatchImportExchangeTitleReq extends BaseRequest {
    @Schema(description = "题型")
    @ExcelProperty(value = "*题型")
    private String titleType;
    @Schema(description = "归属分组")
    @ExcelProperty(value = "*归属分组")
    private String belongGroup;
    @Schema(description = "题干1")
    @ExcelProperty(value = "题干1（互换内容前，可不填）")
    private String prefix;
    @Schema(description = "题干2")
    @ExcelProperty(value = "题干2（互换内容后，可不填）")
    private String suffix;
    @Schema(description = "得分标准")
    @ExcelProperty(value = "得分标准")
    private String scoreStandard;
    @Schema(description = "内容1")
    @ExcelProperty(value = "*互换内容1")
    private String contentOne;
    @Schema(description = "内容2")
    @ExcelProperty(value = "*互换内容2")
    private String contentTwo;
    @Schema(description = "解析")
    @ExcelProperty(value = "解析（可不填）")
    private String analysis;

}
