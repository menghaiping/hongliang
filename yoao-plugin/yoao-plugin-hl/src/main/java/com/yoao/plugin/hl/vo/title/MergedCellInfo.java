package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/17 17:00
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-04-17 17:00
 **/
@Data
public class MergedCellInfo {
    @Schema(description = "合并单元格的值")
    private String cellValue;
    @Schema(description = "合并的起始行")
    private int firstRow;
    @Schema(description = "合并的结束行")
    private int lastRow;
    @Schema(description = "合并的起始列")
    private int firstCol;
    @Schema(description = "合并的结束列")
    private int lastCol;
}
